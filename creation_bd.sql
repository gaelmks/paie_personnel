-- =============================================================================
-- Script de création de la base de données - Gestion de Paie (MERISE)
-- Cohérent avec le MCD : PERSONNEL, BULLETIN (salaire), PRIME, CONGE, RETENUE_SUPPLEMENTAIRE
-- =============================================================================

CREATE DATABASE IF NOT EXISTS paie
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE paie;

-- -----------------------------------------------------------------------------
-- Entité PERSONNEL
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS personnel (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) UNIQUE NOT NULL,
    nom VARCHAR(50) NOT NULL,
    postnom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    fonction VARCHAR(100) NOT NULL,
    telephone VARCHAR(15),
    mail VARCHAR(100),
    salaire_mensuel DECIMAL(12,2) NOT NULL CHECK (salaire_mensuel >= 0),
    date_embauche DATE NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'Actif'
        CHECK (statut IN ('Actif', 'Inactif')),
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_personnel_matricule (matricule),
    INDEX idx_personnel_statut (statut)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
COMMENT 'Entité PERSONNEL - employés';

-- -----------------------------------------------------------------------------
-- Entité BULLETIN (table salaire) - 1 bulletin par (matricule, mois, annee)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS salaire (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) NOT NULL,
    mois VARCHAR(20) NOT NULL,
    annee VARCHAR(4) NOT NULL,
    salaire_mensuel DECIMAL(12,2) NOT NULL CHECK (salaire_mensuel >= 0),
    primes DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (primes >= 0),
    gratification DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (gratification >= 0),
    cnss DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (cnss >= 0),
    ipr DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (ipr >= 0),
    autres_retenues DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (autres_retenues >= 0),
    date_calcul DATE NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_salaire_personnel FOREIGN KEY (matricule) REFERENCES personnel(matricule)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    UNIQUE KEY uk_salaire_matricule_mois_annee (matricule, mois, annee),
    INDEX idx_salaire_matricule (matricule),
    INDEX idx_salaire_periode (mois, annee)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
COMMENT 'Entité BULLETIN - bulletins de paie (salaire)';

-- -----------------------------------------------------------------------------
-- Entité PRIME
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS prime (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) NOT NULL,
    montant DECIMAL(12,2) NOT NULL CHECK (montant >= 0),
    type VARCHAR(100) NOT NULL,
    motif VARCHAR(255),
    date_attribution DATE NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'En attente'
        CHECK (statut IN ('En attente', 'Approuvée', 'Versée')),
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prime_personnel FOREIGN KEY (matricule) REFERENCES personnel(matricule)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_prime_matricule (matricule),
    INDEX idx_prime_statut (statut)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
COMMENT 'Entité PRIME - primes attribuées au personnel';

-- -----------------------------------------------------------------------------
-- Entité CONGE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS conge (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    type VARCHAR(50) NOT NULL,
    motif VARCHAR(255),
    statut VARCHAR(20) NOT NULL DEFAULT 'En attente'
        CHECK (statut IN ('En attente', 'Approuvé', 'Rejeté')),
    impact_salaire DECIMAL(12,2) NOT NULL DEFAULT 0,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_conge_personnel FOREIGN KEY (matricule) REFERENCES personnel(matricule)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_conge_dates CHECK (date_fin >= date_debut),
    INDEX idx_conge_matricule (matricule),
    INDEX idx_conge_dates (date_debut, date_fin),
    INDEX idx_conge_statut (statut)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
COMMENT 'Entité CONGE - congés du personnel';

-- -----------------------------------------------------------------------------
-- Entité RETENUE_SUPPLEMENTAIRE (retenues détaillées hors CNSS/IPR)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS retenues_supplementaires (
    id INT PRIMARY KEY AUTO_INCREMENT,
    matricule VARCHAR(20) NOT NULL,
    montant DECIMAL(12,2) NOT NULL CHECK (montant >= 0),
    type VARCHAR(100) NOT NULL,
    motif VARCHAR(255),
    mois VARCHAR(20) NOT NULL,
    annee VARCHAR(4) NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_retenues_personnel FOREIGN KEY (matricule) REFERENCES personnel(matricule)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_retenues_matricule (matricule),
    INDEX idx_retenues_periode (mois, annee)
) ENGINE=InnoDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci
COMMENT 'Entité RETENUE_SUPPLEMENTAIRE - autres retenues détaillées par période';
