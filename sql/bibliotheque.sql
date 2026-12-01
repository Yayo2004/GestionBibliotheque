CREATE DATABASE IF NOT EXISTS bibliotheque CHARACTER SET utf8mb4;
USE bibliotheque;

CREATE TABLE IF NOT EXISTS document (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  type ENUM('LIVRE','MAGAZINE','DVD') NOT NULL,
  titre VARCHAR(200) NOT NULL,
  annee_publication INT,
  disponible BOOLEAN DEFAULT TRUE,
  -- Livre
  auteur VARCHAR(100), isbn VARCHAR(30), nombre_pages INT, genre VARCHAR(50),
  -- Magazine
  numero_edition INT, mois VARCHAR(20), editeur VARCHAR(100),
  -- DVD
  realisateur VARCHAR(100), duree INT, classification VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS utilisateur (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(80) NOT NULL,
  prenom VARCHAR(80) NOT NULL,
  email VARCHAR(120) UNIQUE NOT NULL,
  date_inscription DATE
);

CREATE TABLE IF NOT EXISTS emprunt (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id BIGINT NOT NULL,
  document_id BIGINT NOT NULL,
  date_emprunt DATE NOT NULL,
  date_retour_prevue DATE NOT NULL,
  date_retour_effective DATE NULL,
  retourne BOOLEAN DEFAULT FALSE,
  FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
  FOREIGN KEY (document_id) REFERENCES document(id)
);
