package com.feusap.gilinc.technician.repository;

import com.feusap.gilinc.technician.domain.Certification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface CertificationRepository extends JpaRepository<Certification, Long> {

    Optional<Certification> findByCodeIgnoreCase(String code);
    Set<Certification> findByCodeIn(Collection<String> codes);
// Charge toutes les certifications correspondant à une liste d'IDs (ex: [1L, 2L])
    Set<Certification> findByIdIn(Collection<Long> ids);

    boolean existsByCodeIgnoreCase(String code);
}

