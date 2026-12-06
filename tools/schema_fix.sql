-- Met la base au niveau du code du Backoffice (colonnes/tables absentes de schema.sql)
USE docmystere;
ALTER TABLE specialite   ADD COLUMN score_final DOUBLE DEFAULT 0;
ALTER TABLE question_qcm ADD COLUMN image_path VARCHAR(255) NULL;
CREATE TABLE IF NOT EXISTS bareme (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    specialite_id           INT    NOT NULL,
    nb_bonnes_reponses      INT    NOT NULL,
    points_bonne_reponse    DOUBLE DEFAULT 0,
    points_mauvaise_reponse DOUBLE DEFAULT 0,
    points_bonne_non_cochee DOUBLE DEFAULT 0,
    UNIQUE KEY uk_bareme (specialite_id, nb_bonnes_reponses),
    FOREIGN KEY (specialite_id) REFERENCES specialite(id) ON DELETE CASCADE
);
