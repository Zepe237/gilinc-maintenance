package com.feusap.gilinc.technician.repository;

import com.feusap.gilinc.technician.domain.Technician;
import com.feusap.gilinc.technician.domain.TechnicianStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface TechnicianRepository extends JpaRepository<Technician, Long>
{
     List<Technician> findBySpecialtyIgnoreCaseAndStatus(String speciality, TechnicianStatus status);
     Optional<Technician> findByEmail(String email);
     @Query(value = "SELECT nextval('technician_employee_code_seq')", nativeQuery = true)
     long nextTechnicianCodeNumber();
}
