package com.offeria.service;

import com.offeria.entity.Report;
import com.offeria.enums.ReportStatus;
import com.offeria.enums.ReportTargetType;
import com.offeria.exception.ApiException;
import com.offeria.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReportService {
    private final ReportRepository reports;
    private final ModerationService moderation;
    private final SuspiciousActivityService suspicious;
    private final SettingService settings;

    public ReportService(ReportRepository reports, ModerationService moderation, SuspiciousActivityService suspicious, SettingService settings) {
        this.reports = reports;
        this.moderation = moderation;
        this.suspicious = suspicious;
        this.settings = settings;
    }

    @Transactional
    public Report create(Long userId, ReportTargetType type, Long targetId, String reason, String description) {
        Long owner = moderation.ownerOfTarget(type, targetId);
        if (owner == null) throw ApiException.notFound("Élément signalé");
        if (owner.equals(userId)) throw ApiException.badRequest("Vous ne pouvez pas signaler votre propre contenu.");
        if (type == ReportTargetType.MESSAGE && !moderation.isMessageParticipant(userId, targetId)) throw ApiException.notFound("Élément signalé");
        if (reports.existsByReporterIdAndTargetTypeAndTargetIdAndStatusIn(userId, type, targetId, List.of(ReportStatus.OPEN, ReportStatus.IN_REVIEW)))
            throw ApiException.conflict("Vous avez déjà signalé cet élément.");
        Report r = new Report();
        r.setReporterId(userId);
        r.setTargetType(type);
        r.setTargetId(targetId);
        r.setReason(reason);
        r.setDescription(description);
        r.setStatus(ReportStatus.OPEN);
        r = reports.save(r);
        long distinct = reports.distinctReporters(type, targetId, LocalDateTime.now().minusDays(7));
        if (distinct >= settings.getInt("security.reports-threshold", 3)) {
            suspicious.flag(owner, "MULTIPLE_REPORTS", distinct + " signalements distincts en 7 jours sur " + type + " #" + targetId, 2);
        }
        return r;
    }
}
