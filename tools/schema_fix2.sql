-- Ajoute à une base docmystere existante les colonnes/tables de la banque Excel
USE docmystere;
ALTER TABLE carte_medicale
    ADD COLUMN examens_paracliniques TEXT AFTER resume,
    ADD COLUMN traitement            TEXT AFTER examens_paracliniques,
    ADD COLUMN mots_voisins          TEXT AFTER traitement;
CREATE TABLE IF NOT EXISTS mot (
    id INT AUTO_INCREMENT PRIMARY KEY, chapitre VARCHAR(100) NOT NULL, categorie VARCHAR(100),
    mot VARCHAR(150) NOT NULL UNIQUE, fiche TEXT, hors_cours TINYINT(1) DEFAULT 0);
CREATE TABLE IF NOT EXISTS mot_voisin (
    mot_id INT NOT NULL, voisin_id INT NOT NULL, rang TINYINT NOT NULL, PRIMARY KEY (mot_id, voisin_id),
    FOREIGN KEY (mot_id) REFERENCES mot(id) ON DELETE CASCADE, FOREIGN KEY (voisin_id) REFERENCES mot(id) ON DELETE CASCADE);
CREATE TABLE IF NOT EXISTS paire_depart (
    id INT AUTO_INCREMENT PRIMARY KEY, mot_a_id INT NOT NULL, mot_b_id INT NOT NULL, rapprochement TEXT, distinction TEXT,
    UNIQUE KEY uk_paire (mot_a_id, mot_b_id),
    FOREIGN KEY (mot_a_id) REFERENCES mot(id) ON DELETE CASCADE, FOREIGN KEY (mot_b_id) REFERENCES mot(id) ON DELETE CASCADE);
