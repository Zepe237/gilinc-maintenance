package com.feusap.gilinc.technician.dto;

import com.feusap.gilinc.technician.domain.Certification;
import com.feusap.gilinc.technician.domain.TechnicianStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

public record TechnicianResponse(
        long id,
        String employeeCode,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phoneNumber,
        String specialty,
        TechnicianStatus status,
        Instant hireDate,
        Set<String> certifications
        ){}
