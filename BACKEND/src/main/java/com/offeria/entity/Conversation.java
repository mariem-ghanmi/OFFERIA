// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "conversations")
public class Conversation extends BaseEntity {

    @Column(name = "participant_a", nullable = false)
    private Long participantA;

    @Column(name = "participant_b", nullable = false)
    private Long participantB;

    @Column(name = "context_type", length = 40)
    private String contextType;

    @Column(name = "context_id")
    private Long contextId;

    @Column(name = "last_message_at")
    private LocalDateTime lastMessageAt;

    public Long getParticipantA() { return participantA; }
    public void setParticipantA(Long participantA) { this.participantA = participantA; }
    public Long getParticipantB() { return participantB; }
    public void setParticipantB(Long participantB) { this.participantB = participantB; }
    public String getContextType() { return contextType; }
    public void setContextType(String contextType) { this.contextType = contextType; }
    public Long getContextId() { return contextId; }
    public void setContextId(Long contextId) { this.contextId = contextId; }
    public LocalDateTime getLastMessageAt() { return lastMessageAt; }
    public void setLastMessageAt(LocalDateTime lastMessageAt) { this.lastMessageAt = lastMessageAt; }
}
