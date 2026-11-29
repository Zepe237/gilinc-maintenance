package com.feusap.gilinc.request.repository;

import com.feusap.gilinc.request.domain.Request;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RequestRepository extends JpaRepository<Request,Long > {
    @Query(value = "SELECT nextval('request_reference_seq')", nativeQuery = true)
    long nextReferenceNumber();
}
