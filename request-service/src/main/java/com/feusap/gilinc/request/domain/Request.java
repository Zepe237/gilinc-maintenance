package com.feusap.gilinc.request.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "request")
@Getter
@Setter
@NoArgsConstructor
public class Request {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(unique = true)
        private String reference;

        @Column(nullable = false)
        private UUID tenantId;

        @Column(nullable = false)
        private UUID locationId;

        private UUID applianceId;          // optional: no nullable = false

        @Column(nullable = false)
        private String description;

        private String photoUrl;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private RequestStatus status;

        @Column(nullable = false)
        private Instant createdAt;
        @Column
        private Instant notifyAt;
        @Version
        private Long version;
        @Column
        private String replacedBy;

        public void close(){
                if(RequestStatus.COMPLETED.equals(this.status)){
                        this.status = RequestStatus.CLOSED;
                }
        }

        /** Only a completed or closed request can be reopened by the tenant. */
        public boolean isReopenable(){
                return RequestStatus.COMPLETED.equals(this.status) || RequestStatus.CLOSED.equals(this.status);
        }

        /** True when the tenant was notified more than {@code window} ago. */
        public boolean isReopenWindowExpired(Instant now, Duration window){
                return this.notifyAt != null && !now.isBefore(this.notifyAt.plus(window));
        }

        /** Sends the request back to validation. */
        public void reopen(){
                this.status = RequestStatus.PENDING_VALIDATION;
                this.notifyAt = null;
        }
        public void replace(String oldreference){
                this.replacedBy= oldreference;
        }
}
