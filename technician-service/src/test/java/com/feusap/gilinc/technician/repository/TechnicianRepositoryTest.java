package com.feusap.gilinc.technician.repository;


import com.feusap.gilinc.technician.domain.Certification;
import com.feusap.gilinc.technician.domain.Technician;
import com.feusap.gilinc.technician.domain.TechnicianStatus;
import lombok.AllArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TechnicianRepositoryTest {

    @Autowired
    private TechnicianRepository technicianRepository;

    @Autowired
    private CertificationRepository certificationRepository;


    @Test
    void findByIdIn_shouldReturnMatchingCertifications() {
        // Given
        Certification c1 = createCert("CCNA", "Cisco CCNA");
        Certification c2 = createCert("HABIL-ELEC", "Habilitation Électrique");
        Certification c3 = createCert("ASP-CONST", "Sécurité Construction");

        // When
        Set<Certification> result = certificationRepository.findByIdIn(List.of(c1.getId(), c3.getId()));

        // Then
        assertThat(result)
                .hasSize(2)
                .extracting(Certification::getCode)
                .containsExactlyInAnyOrder("CCNA", "ASP-CONST");
    }

    @Test
    void findBySpecialtyIgnoreCaseAndStatus_shouldFilterCorrectly() {
        // Given
        Technician availableNetwork = createTechnician("T-26-RES-000001", "a@test.ca", "Réseau", TechnicianStatus.AVAILABLE);
        createTechnician("T-26-RES-000002", "b@test.ca", "Réseau", TechnicianStatus.BUSY);
        createTechnician("T-26-ELE-000003", "c@test.ca", "Électricité", TechnicianStatus.AVAILABLE);

        // When
        List<Technician> found = technicianRepository
                .findBySpecialtyIgnoreCaseAndStatus("réseau", TechnicianStatus.AVAILABLE);

        // Then
        assertThat(found)
                .hasSize(1)
                .first()
                .extracting(Technician::getEmployeeCode)
                .isEqualTo(availableNetwork.getEmployeeCode());
    }

    private Certification createCert(String code, String name) {
        Certification cert = new Certification();
        cert.setCode(code);
        cert.setName(name);
        return certificationRepository.save(cert);
    }

    private Technician createTechnician(String code, String email, String specialty, TechnicianStatus status) {
        Technician tech = new Technician();
        tech.setEmployeeCode(code);
        tech.setFirstName("Test");
        tech.setLastName("User");
        tech.setEmail(email);
        tech.setPhoneNumber("514-555-0000");
        tech.setSpecialty(specialty);
        tech.setStatus(status);
        tech.setHireDate(Instant.now());
        return technicianRepository.save(tech);
    }
}
