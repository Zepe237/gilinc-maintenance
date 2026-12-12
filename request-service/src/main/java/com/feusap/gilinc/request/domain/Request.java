package com.feusap.gilinc.request.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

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

        private UUID applianceId;          // facultatif : pas de nullable = false

        @Column(nullable = false)
        private String description;

        private String photoUrl;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private RequestStatus status;

        @Column(nullable = false)
        private Instant createdAt;
        @Column(nullable = false)
        private Instant notifyAt;
        @Version
        private Long version;

        public void close(){
                if(this.status!= RequestStatus.CLOSED){
                        this.status = RequestStatus.CLOSED ;
                }
        }
}