package com.feusap.gilinc.technician.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.text.Normalizer;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Year;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
@Entity
@Table(name = "technician")
@NoArgsConstructor
@Getter
@Setter
public class Technician {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  long id;
    @Column(nullable = false)
    private String employeeCode;
    @Column(nullable = false)
    private String firstName;
    private String lastName;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String phoneNumber;
    @Column(nullable = false)
    private String specialty;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TechnicianStatus status;
    @Column(nullable = false)
    private Instant hireDate;
    @ManyToMany
    @JoinTable(
            name = "technician_certifications",
            joinColumns = @JoinColumn(name = "technician_id"),
            inverseJoinColumns = @JoinColumn(name = "certification_id")
    )
    private Set<Certification> certifications = new HashSet<>();




    // --- Méthodes métier de manipulation ---

    public void updateContactInfo(String email, String phoneNumber) {
        this.email = requireNonBlank(email, "L'email est obligatoire");
        this.phoneNumber = phoneNumber;
    }

    public void updateIdentity(String firstName, String lastName) {
        this.firstName = requireNonBlank(firstName, "Le prénom est obligatoire");
        this.lastName = requireNonBlank(lastName, "Le nom est obligatoire");
    }

    public void changeSpecialty(String newSpecialty) {
        this.specialty = requireNonBlank(newSpecialty, "La spécialité ne peut pas être vide");
    }

    public void assignToIntervention() {
        if (this.status == TechnicianStatus.ON_LEAVE || this.status == TechnicianStatus.INACTIVE) {
            throw new IllegalStateException("Impossible d'affecter un technicien inactif ou en congé");
        }
        this.status = TechnicianStatus.BUSY;
    }

    public void markAsAvailable() {
        if (this.status == TechnicianStatus.INACTIVE) {
            throw new IllegalStateException("Un technicien inactif doit d'abord être réactivé");
        }
        this.status = TechnicianStatus.AVAILABLE;
    }

    public void putOnLeave() {
        this.status = TechnicianStatus.ON_LEAVE;
    }

    public void deactivate() {
        this.status = TechnicianStatus.INACTIVE;
    }

    public void addCertification(Certification certification) {
        String validCert = requireNonBlank(certification.getCode(), "La certification ne peut pas être vide");
        this.certifications.add(certification);
    }

    public boolean removeCertification(String certification) {
        if (certification == null) return false;
        return this.certifications.remove(certification.trim());
    }

    public boolean isAvailable() {
        return this.status == TechnicianStatus.AVAILABLE;
    }

    public String getFullName() {
        return this.firstName + " " + this.lastName;
    }


    public Set<Certification> getCertifications() {
        return Collections.unmodifiableSet(certifications);
    }

    // --- Utilitaire interne & equals/hashCode ---

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Technician that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}