CREATE DATABASE IF NOT EXISTS gestion_patients
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_patients;

CREATE TABLE role (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    nom  VARCHAR(20) NOT NULL UNIQUE
) ENGINE=InnoDB;

INSERT INTO role (nom) VALUES ('MEDECIN'), ('PATIENT');

CREATE TABLE utilisateur (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nom           VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe  VARCHAR(255) NOT NULL,
    role_id       INT NOT NULL,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_utilisateur_role
        FOREIGN KEY (role_id) REFERENCES role(id)
) ENGINE=InnoDB;

CREATE TABLE patient (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    utilisateur_id INT NOT NULL UNIQUE,
    CONSTRAINT fk_patient_utilisateur
        FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
        ON DELETE CASCADE
) ENGINE=InnoDB;
