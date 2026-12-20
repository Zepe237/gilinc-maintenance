package com.feusap.gilinc.technician.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "certification")
@Getter
@Setter
@NoArgsConstructor
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code; // ex: "CCNA", "ASP-CONST", "HABIL-ELEC"

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    private String description;
}

