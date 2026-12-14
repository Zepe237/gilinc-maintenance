package com.feusap.gilinc.request.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "request_audit")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RequestAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "request_audit_seq")
    @SequenceGenerator(name = "request_audit_seq", sequenceName = "request_audit_seq", allocationSize = 50)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status", nullable = false, length = 30)
    private RequestStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30)
    private RequestStatus newStatus;

    @Column(nullable = false, length = 100)
    private String actor;

    private String reason;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    private RequestAudit(Long requestId, RequestStatus oldStatus, RequestStatus newStatus,
                         String actor, String reason) {
        this.requestId = requestId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.actor = actor;
        this.reason = reason;
        this.occurredAt = Instant.now();
    }

    public static RequestAudit systemClosure(Request request) {
        return new RequestAudit(request.getId(), RequestStatus.COMPLETED, RequestStatus.CLOSED,
                "SYSTEM", "Fermeture automatique après 48 h");
    }
}