-- Séquence pour le matricule technicien (T-26-RES-000042)
CREATE SEQUENCE IF NOT EXISTS technician_employee_code_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

-- Table principale des techniciens
CREATE TABLE technician (
                             id BIGSERIAL PRIMARY KEY,
                             employee_code VARCHAR(20) NOT NULL UNIQUE,
                             first_name VARCHAR(100) NOT NULL,
                             last_name VARCHAR(100),
                             email VARCHAR(150) NOT NULL UNIQUE,
                             phone_number VARCHAR(30) NOT NULL,
                             specialty VARCHAR(100) NOT NULL,
                             status VARCHAR(30) NOT NULL,
                             hire_date TIMESTAMP WITH TIME ZONE NOT NULL
);

-- Référentiel des certifications
CREATE TABLE certification (
                                id BIGSERIAL PRIMARY KEY,
                                code VARCHAR(30) NOT NULL UNIQUE,
                                name VARCHAR(150) NOT NULL UNIQUE,
                                description TEXT
);

-- Table d'association Many-to-Many (Techniciens <-> Certifications)
CREATE TABLE technician_certifications (
                                           technician_id BIGINT NOT NULL,
                                           certification_id BIGINT NOT NULL,
                                           obtained_date DATE,
                                           expiration_date DATE,
                                           CONSTRAINT pk_technician_certifications PRIMARY KEY (technician_id, certification_id),
                                           CONSTRAINT fk_tech_cert_technician
                                               FOREIGN KEY (technician_id) REFERENCES technician (id) ON DELETE CASCADE,
                                           CONSTRAINT fk_tech_cert_certification
                                               FOREIGN KEY (certification_id) REFERENCES certification (id) ON DELETE RESTRICT
);

CREATE INDEX idx_technician_specialty_status ON technician (specialty, status);
