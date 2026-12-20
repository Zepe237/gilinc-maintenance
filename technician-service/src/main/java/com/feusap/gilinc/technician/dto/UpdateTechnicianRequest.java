package com.feusap.gilinc.technician.dto;

import com.feusap.gilinc.technician.domain.Certification;
import com.feusap.gilinc.technician.domain.TechnicianStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record UpdateTechnicianRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        String phoneNumber,
        @NotBlank String specialty,
        TechnicianStatus status,
        Set<String> certifications
) {}