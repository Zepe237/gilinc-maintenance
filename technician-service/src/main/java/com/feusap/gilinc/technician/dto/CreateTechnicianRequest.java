package com.feusap.gilinc.technician.dto;

import com.feusap.gilinc.technician.domain.Certification;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record CreateTechnicianRequest(

        @NotBlank(message = "Le prénom est obligatoire")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        String lastName,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

        String phoneNumber,

        @NotBlank(message = "La spécialité est obligatoire")
        String specialty,

        Set<String> certifications
) {}