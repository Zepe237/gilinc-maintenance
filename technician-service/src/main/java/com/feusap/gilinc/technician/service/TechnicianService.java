package com.feusap.gilinc.technician.service;

import com.feusap.gilinc.technician.domain.Certification;
import com.feusap.gilinc.technician.domain.Technician;
import com.feusap.gilinc.technician.domain.TechnicianStatus;
import com.feusap.gilinc.technician.dto.CreateTechnicianRequest;
import com.feusap.gilinc.technician.dto.TechnicianResponse;
import com.feusap.gilinc.technician.dto.UpdateTechnicianRequest;
import com.feusap.gilinc.technician.exception.TechnicianNotFoundException;
import com.feusap.gilinc.technician.exception.UserDataRetrievalException;
import com.feusap.gilinc.technician.mapper.TechnicianMapper;
import com.feusap.gilinc.technician.repository.CertificationRepository;
import com.feusap.gilinc.technician.repository.TechnicianRepository;
import lombok.AllArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.Instant;
import java.time.Year;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TechnicianService {
    private final TechnicianRepository technicianRepository;
    private final TechnicianMapper technicianMapper;
    private final CertificationRepository certificationRepository;
    public TechnicianResponse createTechnician(CreateTechnicianRequest technicianRequest){
        Set<Certification> certifications = resolveCertifications(technicianRequest.certifications());
        Technician technician = technicianMapper.toTechnician(technicianRequest,certifications);
        long number = technicianRepository.nextTechnicianCodeNumber();
        technician.setEmployeeCode(generateEmployeeCode(technician.getSpecialty(), number));
        technician.setStatus(TechnicianStatus.AVAILABLE);
        technician.setHireDate(Instant.now());technician.setCertifications(certifications);
        return technicianMapper.toResponse(technicianRepository.save(technician));
    }
    @Transactional
    public TechnicianResponse updateTechnician(UpdateTechnicianRequest updateTechnicianRequest){
        try{
            Optional<Technician> existedtechnician = technicianRepository.findByEmail(updateTechnicianRequest.email());
            if(existedtechnician.isEmpty()){
                throw new TechnicianNotFoundException(updateTechnicianRequest.email());
            }
            Technician toUpdate = existedtechnician.get();
            toUpdate.setFirstName(updateTechnicianRequest.firstName());
            toUpdate.setLastName(updateTechnicianRequest.lastName());
            toUpdate.setEmail(updateTechnicianRequest.email());
            toUpdate.setPhoneNumber(updateTechnicianRequest.phoneNumber());
            toUpdate.setStatus(updateTechnicianRequest.status());
            Set<Certification> certifications = resolveCertifications(updateTechnicianRequest.certifications());
            toUpdate.setCertifications(certifications);
             return technicianMapper.toResponse(technicianRepository.save(toUpdate));
        }catch (DataAccessException e) {
            throw new UserDataRetrievalException(e);
        }
    }

    public static String generateEmployeeCode(String specialty, long number) {
        // 1. Deux derniers chiffres de l'année (ex: 2026 -> 26)
        int shortYear = Year.now().getValue() % 100;

        // 2. Code de spécialité sur 3 lettres majuscules sans accents (ex: "Réseau" -> "RES")
        String specialtyCode = extractSpecialtyCode(specialty);

        // 3. Assemblage final : T-26-RES-000042
        return String.format("T-%02d-%s-%06d", shortYear, specialtyCode, number);
    }

    private static String extractSpecialtyCode(String specialty) {
        if (specialty == null || specialty.isBlank()) {
            return "GEN";
        }
        String clean = Normalizer.normalize(specialty.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase()
                .replaceAll("[^A-Z0-9]", "");

        if (clean.isEmpty()) {
            return "GEN";
        }
        return clean.substring(0, Math.min(clean.length(), 3));
    }

    private Set<Certification> resolveCertifications(Set<String> certificationCodes) {
        if (certificationCodes == null || certificationCodes.isEmpty()) {
            return new HashSet<>();
        }

        // Normalisation en majuscules pour correspondre aux codes en base
        Set<String> normalizedCodes = certificationCodes.stream()
                .filter(code -> code != null && !code.isBlank())
                .map(code -> code.trim().toUpperCase())
                .collect(Collectors.toSet());

        Set<Certification> foundCertifications = certificationRepository.findByCodeIn(normalizedCodes);

        if (foundCertifications.size() != normalizedCodes.size()) {
            throw new IllegalArgumentException("Une ou plusieurs certifications demandées sont introuvables");
        }

        return foundCertifications;
    }


}
