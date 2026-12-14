package com.feusap.gilinc.request.repository;

import com.feusap.gilinc.request.domain.RequestAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<RequestAudit, Long> {
}
