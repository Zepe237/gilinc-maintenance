package com.feusap.gilinc.technician.service;


import com.feusap.gilinc.technician.domain.Certification;
import com.feusap.gilinc.technician.domain.Technician;
import com.feusap.gilinc.technician.domain.TechnicianStatus;
import com.feusap.gilinc.technician.dto.CreateTechnicianRequest;
import com.feusap.gilinc.technician.dto.TechnicianResponse;
import com.feusap.gilinc.technician.mapper.TechnicianMapper;
import com.feusap.gilinc.technician.repository.CertificationRepository;
import com.feusap.gilinc.technician.repository.TechnicianRepository;
import lombok.AllArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.Year;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@AllArgsConstructor
class TechnicianServiceTest {

    @Mock
    private final TechnicianRepository technicianRepository;

    @Mock
    private final CertificationRepository certificationRepository;

    private final TechnicianMapper technicianMapper;
    private final TechnicianService technicianService;


    @Test
    void createTechnician_shouldGenerateFormattedEmployeeCodeAndSave() {
        // Given
        CreateTechnicianRequest request = new CreateTechnicianRequest(
                "Jean",
                "Tremblay",
                "jean.tremblay@entreprise.ca",
                "819-555-0199",
                "Réseau",
                Set.of("CCNA")

        );

        Certification ccna = new Certification();
        ccna.setId(1L);
        ccna.setCode("CCNA");
        ccna.setName("Cisco CCNA");

        when(certificationRepository.findByCodeIn(Set.of("CCNA"))).thenReturn(Set.of(ccna));
        when(technicianRepository.nextTechnicianCodeNumber()).thenReturn(42L);
        when(technicianRepository.save(any(Technician.class))).thenAnswer(invocation -> {
            Technician tech = invocation.getArgument(0);
            tech.setId(10L);
            return tech;
        });

        // When
        TechnicianResponse response = technicianService.createTechnician(request);

        // Then
        String expectedYear = String.format("%02d", Year.now().getValue() % 100);
        String expectedCode = "T-" + expectedYear + "-RES-000042";

        ArgumentCaptor<Technician> captor = ArgumentCaptor.forClass(Technician.class);
        verify(technicianRepository).save(captor.capture());

        Technician savedEntity = captor.getValue();
        assertThat(savedEntity.getEmployeeCode()).isEqualTo(expectedCode);
        assertThat(savedEntity.getStatus()).isEqualTo(TechnicianStatus.AVAILABLE);
        assertThat(savedEntity.getCertifications()).containsExactly(ccna);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.employeeCode()).isEqualTo(expectedCode);
        assertThat(response.certifications()).containsExactly("CCNA");
    }

    @Test
    void createTechnician_whenCertificationDoesNotExist_shouldThrowExceptionAndNotSave() {
        // Given
        CreateTechnicianRequest request = new CreateTechnicianRequest(
                "Marc",
                "Gagnon",
                "marc.gagnon@entreprise.ca",
                "819-555-0144",
                "Électricité",
                Set.of("CCNA", "INEXISTANTE")
        );

        Certification ccna = new Certification();
        ccna.setId(1L);
        ccna.setCode("CCNA");

        // La base ne retourne qu'une seule certification sur les deux demandées
        when(certificationRepository.findByCodeIn(Set.of("CCNA", "INEXISTANTE")))
                .thenReturn(Set.of(ccna));

        // When / Then
        assertThatThrownBy(() -> technicianService.createTechnician(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("introuvables");

        verify(technicianRepository, never()).save(any());
        verify(technicianRepository, never()).nextTechnicianCodeNumber();
    }
}
