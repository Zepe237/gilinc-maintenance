package com.feusap.gilinc.technician.mapper;

import com.feusap.gilinc.technician.domain.Certification;
import com.feusap.gilinc.technician.domain.Technician;
import com.feusap.gilinc.technician.domain.TechnicianStatus;
import com.feusap.gilinc.technician.dto.CreateTechnicianRequest;
import com.feusap.gilinc.technician.dto.TechnicianResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TechnicianMapper {

    public Technician toTechnician(CreateTechnicianRequest request, Set<Certification> certifications) {
        if (request == null) {
            return null;
        }

        Technician technician = new Technician();
        technician.setFirstName(request.firstName());
        technician.setLastName(request.lastName());
        technician.setEmail(request.email()); // Correction : request.email() et non technician.getEmail()
        technician.setPhoneNumber(request.phoneNumber());
        technician.setCertifications(certifications != null ? certifications : new HashSet<>());

        return technician;
    }

    public TechnicianResponse toResponse(Technician technician) {
        if (technician == null) {
            return null;
        }

        Set<String> certificationCodes = (technician.getCertifications() == null)
                ? Collections.emptySet()
                : technician.getCertifications().stream()
                  .map(Certification::getCode)
                  .collect(Collectors.toUnmodifiableSet());

        return new TechnicianResponse(
                technician.getId(),
                technician.getEmployeeCode(),
                technician.getFirstName(),
                technician.getLastName(),
                technician.getFullName(),
                technician.getEmail(),
                technician.getPhoneNumber(),
                technician.getSpecialty(),
                technician.getStatus(),
                technician.getHireDate(),
                certificationCodes
        );
    }
}
