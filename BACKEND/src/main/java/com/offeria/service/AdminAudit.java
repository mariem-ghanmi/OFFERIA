package com.offeria.service;

import com.offeria.entity.AdminAction;
import com.offeria.repository.AdminActionRepository;
import org.springframework.stereotype.Service;

/** Trace des actions administratives sensibles (module 36). Ne stocke aucun secret. */
@Service
public class AdminAudit {
    private final AdminActionRepository repo;

    public AdminAudit(AdminActionRepository repo) { this.repo = repo; }

    public void log(Long adminId, String action, String targetType, Long targetId, String detail) {
        AdminAction a = new AdminAction();
        a.setAdminId(adminId);
        a.setAction(action);
        a.setTargetType(targetType);
        a.setTargetId(targetId);
        a.setDetail(detail == null ? null : (detail.length() > 5000 ? detail.substring(0, 5000) : detail));
        repo.save(a);
    }
}
