package com.feusap.gilinc.request.repository;

import com.feusap.gilinc.request.domain.Request;
import com.feusap.gilinc.request.domain.RequestStatus;
import com.feusap.gilinc.request.dto.RequestResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.sql.Time;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RequestRepository extends JpaRepository<Request,Long > {
    @Query(value = "SELECT nextval('request_reference_seq')", nativeQuery = true)
    long nextReferenceNumber();
    List<Request> findByStatusAndNotifyAtBefore(RequestStatus status, Instant timeToclose);
    Optional<Request> findByReference(String reference);
}
