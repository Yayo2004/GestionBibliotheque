-- Donnees d'exemple (a executer APRES bibliotheque.sql)
USE bibliotheque;

INSERT INTO utilisateur (nom, prenom, email, date_inscription) VALUES
  ('Alaoui',  'Sara',   'sara.alaoui@example.com',  CURDATE()),
  ('Benani',  'Youssef','youssef.benani@example.com', CURDATE()),
  ('El Idrissi','Salma','salma.elidrissi@example.com', CURDATE());

INSERT INTO document (type, titre, annee_publication, disponible, auteur, isbn, nombre_pages, genre) VALUES
  ('LIVRE', 'Java Avance',             2022, TRUE, 'J. Dupont',   '978-2-1234-5678-9', 450, 'Informatique'),
  ('LIVRE', 'Le Petit Prince',         1943, TRUE, 'A. de Saint-Exupery', '978-2-0702-4752-8', 96, 'Roman'),
  ('LIVRE', 'Algorithmique',           2019, TRUE, 'T. Cormen',   '978-2-1008-0135-4', 1292, 'Informatique');

INSERT INTO document (type, titre, annee_publication, disponible, numero_edition, mois, editeur) VALUES
  ('MAGAZINE', 'Science & Vie', 2024, TRUE, 1280, 'Mars',  'Excelsior'),
  ('MAGAZINE', 'National Geographic', 2024, TRUE, 310, 'Juin', 'NG Partners');

INSERT INTO document (type, titre, annee_publication, disponible, realisateur, duree, genre, classification) VALUES
  ('DVD', 'Inception',    2010, TRUE, 'C. Nolan',  148, 'Science-fiction', 'PG-13'),
  ('DVD', 'Interstellar', 2014, TRUE, 'C. Nolan',  169, 'Science-fiction', 'PG-13');
