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

    private static final String SYSTEM_ACTOR = "SYSTEM";
    private static final String TENANT_ACTOR = "TENANT";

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
                SYSTEM_ACTOR, "Closed automatically 48 hours after the tenant was notified");
    }

    /** The tenant reopened the request within the 48-hour window. */
    public static RequestAudit tenantReopening(Request request, RequestStatus oldStatus) {
        return new RequestAudit(request.getId(), oldStatus, request.getStatus(),
                TENANT_ACTOR, "Reopened by the tenant within 48 hours of notification");
    }

    /** The tenant asked to reopen after the 48-hour window: the request is closed and replaced. */
    public static RequestAudit replacementClosure(Request request, RequestStatus oldStatus, String newReference) {
        return new RequestAudit(request.getId(), oldStatus, request.getStatus(),
                TENANT_ACTOR, "Reopen requested after the 48-hour window; replaced by request " + newReference);
    }
}
