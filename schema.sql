-- =============================================
-- DocMystère — Script de création de la base
-- =============================================

CREATE DATABASE IF NOT EXISTS docmystere
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE docmystere;

-- =============================================
-- TABLE 1 : personne (admin + enseignants)
-- =============================================
CREATE TABLE IF NOT EXISTS personne (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nom           VARCHAR(80)  NOT NULL,
    prenom        VARCHAR(80)  NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    telephone     VARCHAR(20),
    mot_de_passe  VARCHAR(255) NOT NULL,
    role          ENUM('admin','enseignant') DEFAULT 'enseignant',
    specialite    VARCHAR(80),
    branche       VARCHAR(80),
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Admin par défaut (mot de passe : admin123)
INSERT INTO personne (nom, prenom, email, telephone, mot_de_passe, role)
VALUES (
    'Admin', 'DocMystere',
    'admin@docmystere.ma',
    '0600000000',
    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
    'admin'
);

-- =============================================
-- TABLE 2 : branche
-- =============================================
CREATE TABLE IF NOT EXISTS branche (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    nom   VARCHAR(100) NOT NULL,
    icone VARCHAR(100)
);

INSERT INTO branche (nom, icone) VALUES
('Médecine interne',    'ic_medecine_interne'),
('Chirurgie',           'ic_chirurgie'),
('Pédiatrie',           'ic_pediatrie'),
('Gynécologie',         'ic_gynecologie'),
('Urgences',            'ic_urgences'),
('Réanimation',         'ic_reanimation');

-- =============================================
-- TABLE 3 : specialite
-- =============================================
CREATE TABLE IF NOT EXISTS specialite (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    icone       VARCHAR(100),
    description TEXT,
    branche_id  INT NOT NULL,
    score_final DOUBLE DEFAULT 0,
    FOREIGN KEY (branche_id) REFERENCES branche(id) ON DELETE CASCADE
);

INSERT INTO specialite (nom, icone, description, branche_id) VALUES
('Gastro-entérologie',  'ic_gastro',       'Maladies digestives',          1),
('Cardiologie',         'ic_cardio',       'Maladies du cœur',             1),
('Pneumologie',         'ic_pneumo',       'Maladies respiratoires',       1),
('Néphrologie',         'ic_nephro',       'Maladies du rein',             1),
('Neurologie',          'ic_neuro',        'Maladies du système nerveux',  1),
('ORL',                 'ic_orl',          'Oto-rhino-laryngologie',       1),
('Chirurgie viscérale', 'ic_chir_visc',    'Chirurgie des organes',        2),
('Chirurgie orthopédique','ic_chir_ortho', 'Chirurgie des os et muscles',  2),
('Pédiatrie générale',  'ic_pedia',        'Médecine de l enfant',         3),
('Gynécologie médicale','ic_gyneco',       'Santé féminine',               4);

-- =============================================
-- TABLE 4 : carte_medicale (enrichie)
-- =============================================
CREATE TABLE IF NOT EXISTS carte_medicale (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    enseignant_id     INT          NOT NULL,
    specialite_id     INT          NOT NULL,
    nom               VARCHAR(150) NOT NULL,
    categorie         VARCHAR(100),
    appareil          VARCHAR(100),
    localisation      VARCHAR(150),
    fonction          TEXT,
    contexte          TEXT,
    definition        TEXT         NOT NULL,
    signes_cliniques  TEXT         NOT NULL,
    pieges            TEXT,
    resume            TEXT,
    -- Colonnes complémentaires de la banque de contenu Excel
    examens_paracliniques TEXT,
    traitement            TEXT,
    mots_voisins          TEXT,
    date_creation    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
                      ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enseignant_id) REFERENCES personne(id)    ON DELETE CASCADE,
    FOREIGN KEY (specialite_id) REFERENCES specialite(id)  ON DELETE CASCADE
);

CREATE INDEX idx_specialite_id ON carte_medicale(specialite_id);
CREATE INDEX idx_enseignant_id ON carte_medicale(enseignant_id);

-- =============================================
-- TABLE 5 : carte_differentiel
-- =============================================
CREATE TABLE IF NOT EXISTS carte_differentiel (
    carte_id         INT NOT NULL,
    differentiel_id  INT NOT NULL,
    PRIMARY KEY (carte_id, differentiel_id),
    FOREIGN KEY (carte_id)        REFERENCES carte_medicale(id) ON DELETE CASCADE,
    FOREIGN KEY (differentiel_id) REFERENCES carte_medicale(id) ON DELETE CASCADE
);

-- =============================================
-- TABLE 6 : question_qcm
-- =============================================
CREATE TABLE IF NOT EXISTS question_qcm (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    carte_id INT  NOT NULL,
    enonce   TEXT NOT NULL,
    image_path VARCHAR(255) NULL,
    FOREIGN KEY (carte_id) REFERENCES carte_medicale(id) ON DELETE CASCADE
);

-- =============================================
-- TABLE 7 : choix_reponse
-- =============================================
CREATE TABLE IF NOT EXISTS choix_reponse (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    question_id   INT          NOT NULL,
    texte         VARCHAR(300) NOT NULL,
    bonne_reponse TINYINT(1)   DEFAULT 0,
    FOREIGN KEY (question_id) REFERENCES question_qcm(id) ON DELETE CASCADE
);

-- =============================================
-- TABLE 8 : bareme (points du QCM par spécialité)
-- =============================================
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

-- =============================================
-- TABLE 9 : mot (dictionnaire de la banque, feuille « Mots »)
-- =============================================
CREATE TABLE IF NOT EXISTS mot (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    chapitre   VARCHAR(100) NOT NULL,
    categorie  VARCHAR(100),
    mot        VARCHAR(150) NOT NULL UNIQUE,
    fiche      TEXT,
    hors_cours TINYINT(1) DEFAULT 0
);

-- =============================================
-- TABLE 10 : mot_voisin (jusqu'à 4 voisins par mot, rang 1 à 4)
-- =============================================
CREATE TABLE IF NOT EXISTS mot_voisin (
    mot_id    INT     NOT NULL,
    voisin_id INT     NOT NULL,
    rang      TINYINT NOT NULL,
    PRIMARY KEY (mot_id, voisin_id),
    FOREIGN KEY (mot_id)    REFERENCES mot(id) ON DELETE CASCADE,
    FOREIGN KEY (voisin_id) REFERENCES mot(id) ON DELETE CASCADE
);

-- =============================================
-- TABLE 11 : paire_depart (feuille « Paires de départ »)
-- =============================================
CREATE TABLE IF NOT EXISTS paire_depart (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    mot_a_id      INT NOT NULL,
    mot_b_id      INT NOT NULL,
    rapprochement TEXT,
    distinction   TEXT,
    UNIQUE KEY uk_paire (mot_a_id, mot_b_id),
    FOREIGN KEY (mot_a_id) REFERENCES mot(id) ON DELETE CASCADE,
    FOREIGN KEY (mot_b_id) REFERENCES mot(id) ON DELETE CASCADE
);

-- >>>>> DEBUT CONTENU EXCEL (généré par tools/import_excel.py — ne pas modifier à la main) >>>>>
-- =============================================
-- Banque de contenu Excel — feuille « Lisez-moi » :
--   Doc Mystère — Banque de contenu, version 1
--   Date : 12/11/2026. Chapitres : appendicite, péritonite, cholécystite.
--
--   Feuilles « Appendicite », « Péritonite », « Cholécystite »
--   Une ligne par diagnostic. Colonnes fixes demandées, dans cet ordre : Thème, Diagnostic, Type, Signes cliniques, Examens paracliniques.
--   Type = Principal, Différentiel, Forme clinique, Forme étiologique, Stade évolutif, Complication ou Complication postopératoire. La ligne du diagnostic principal est en bleu clair.
--   Les colonnes à en-tête gris (Fiche, Causes et lésions, Traitement et suites, Mots voisins) sont complémentaires : elles peuvent être ignorées à l'import.
--   Dans une cellule, les éléments sont séparés par « ; » (espace, point-virgule, espace). Une cellule vide signifie que le cours ne détaille pas ce point : rien n'a été ajouté pour la remplir.
--   Les colonnes Signes cliniques et Examens paracliniques contiennent d'abord les mots de la banque, puis, quand le cours décrit le tableau, quelques précisions tirées du même cours.
--
--   Feuille « Mots »
--   Une ligne par mot du jeu (113 mots) : chapitre, catégorie, fiche courte, et jusqu'à 4 mots voisins pouvant jouer dans la même manche.
--   Les mots de la banque utilisés dans les trois feuilles de chapitre sont écrits exactement comme dans la colonne « Mot » : la feuille « Mots » sert de dictionnaire.
--   Un mot voisin peut appartenir à un autre chapitre : la colonne « Chapitre » de sa propre ligne l'indique.
--
--   Feuille « Paires de départ »
--   12 paires de mots proches pour les premiers tests, avec ce qui les rapproche et ce qui les distingue.
--
--   Sources
--   Appendicite et péritonite : cours de pathologie chirurgicale du Pr K. Ibn Majdoub Hassani, 3e année, Faculté de médecine de Fès, 2019.
--   Cholécystite : résumé « La cholécystite » de L'Auberge Médicale (résumé d'étudiants). Ce chapitre reste à valider par l'encadrant.
--   Un seul mot est hors cours : « Signe de l'obturateur » (Manuel MSD, version professionnelle, révisé en juillet 2024). Il est marqué « Oui » dans la colonne « Hors cours ».
--   Les fiches des trois diagnostics principaux résument les mêmes cours.
-- =============================================
-- Import ADDITIF : rien n'est supprimé, aucun doublon si on le relance.
SET NAMES utf8mb4;

SET @e = (SELECT id FROM personne WHERE role = 'admin' ORDER BY id LIMIT 1);
INSERT INTO branche (nom, icone) SELECT 'Chirurgie', 'ic_chirurgie' FROM DUAL
    WHERE NOT EXISTS (SELECT 1 FROM branche WHERE nom = 'Chirurgie');
SET @b = (SELECT id FROM branche WHERE nom = 'Chirurgie' ORDER BY id LIMIT 1);

-- ----- Spécialités : une par feuille de chapitre -----
INSERT INTO specialite (nom, icone, description, branche_id) SELECT 'Appendicite', NULL, 'Chapitre Appendicite', @b FROM DUAL
    WHERE NOT EXISTS (SELECT 1 FROM specialite WHERE nom = 'Appendicite' AND branche_id = @b);
INSERT INTO specialite (nom, icone, description, branche_id) SELECT 'Péritonite', NULL, 'Chapitre Péritonite', @b FROM DUAL
    WHERE NOT EXISTS (SELECT 1 FROM specialite WHERE nom = 'Péritonite' AND branche_id = @b);
INSERT INTO specialite (nom, icone, description, branche_id) SELECT 'Cholécystite', NULL, 'Chapitre Cholécystite', @b FROM DUAL
    WHERE NOT EXISTS (SELECT 1 FROM specialite WHERE nom = 'Cholécystite' AND branche_id = @b);

-- ----- Cartes : 53 diagnostics des feuilles Appendicite (21), Péritonite (17), Cholécystite (15) -----
DROP TEMPORARY TABLE IF EXISTS tmp_carte;
CREATE TEMPORARY TABLE tmp_carte (theme VARCHAR(100), nom VARCHAR(150), categorie VARCHAR(100), contexte TEXT,
    definition TEXT, signes_cliniques TEXT, resume TEXT, examens_paracliniques TEXT, traitement TEXT, mots_voisins TEXT);
INSERT INTO tmp_carte VALUES
    ('Appendicite', 'Appendicite aiguë', 'Principal', 'Obstruction appendiculaire ; Stercolithe ; Tumeur carcinoïde', 'Inflammation aiguë de l''appendice. Urgence chirurgicale abdominale fréquente, de diagnostic clinique.', 'Douleur de la fosse iliaque droite ; Fébricule ; Langue saburrale ; Point de McBurney ; Signe de Blumberg ; Signe de Rovsing ; Défense de la fosse iliaque droite ; Douleur latéro-rectale droite', 'Examens : Hyperleucocytose à polynucléaires neutrophiles ; Appendice incompressible ; Stercolithe
Traitement : Appendicectomie ; Incision de McBurney ; Incision de Jalaguier ; Laparotomie médiane ; Drainage percutané', 'Hyperleucocytose à polynucléaires neutrophiles ; Appendice incompressible ; Stercolithe', 'Appendicectomie ; Incision de McBurney ; Incision de Jalaguier ; Laparotomie médiane ; Drainage percutané', 'Cholécystite aiguë lithiasique ; Péritonite appendiculaire ; Salpingite'),
    ('Appendicite', 'Appendicite catarrhale', 'Stade évolutif', NULL, 'Premier stade : appendice rouge, turgescent, congestif. Mortalité de 0,01 %.', '', 'Traitement : Appendicectomie', NULL, 'Appendicectomie', 'Appendicite suppurée ; Appendicite gangreneuse ; Hydrocholécyste'),
    ('Appendicite', 'Appendicite suppurée', 'Stade évolutif', NULL, 'Stade abcédé : micro-abcès dans la paroi, inflammation autour de l''appendice. Mortalité de 0,7 %.', '', 'Traitement : Appendicectomie', NULL, 'Appendicectomie', 'Appendicite catarrhale ; Appendicite gangreneuse ; Pyocholécyste'),
    ('Appendicite', 'Appendicite gangreneuse', 'Stade évolutif', NULL, 'Nécrose suppurée de toute la paroi. Rare, elle conduit à la perforation.', '', 'Traitement : Appendicectomie', NULL, 'Appendicectomie', 'Appendicite suppurée ; Cholécystite gangréneuse ; Péritonite appendiculaire'),
    ('Appendicite', 'Plastron appendiculaire', 'Complication', NULL, 'Péritonite localisée : empâtement et masse douloureuse de la fosse iliaque droite. Antibiotiques d''abord, appendicectomie différée à 6 mois.', 'Empâtement de la fosse iliaque droite ; Masse douloureuse de la fosse iliaque droite', 'Examens : Échographie ou scanner : agglutination des anses', 'Échographie ou scanner : agglutination des anses', NULL, 'Abcès appendiculaire ; Abcès périvésiculaire ; Défense de la fosse iliaque droite'),
    ('Appendicite', 'Abcès appendiculaire', 'Complication', NULL, 'Collection autour de l''appendice, avec signes de ramollissement à l''imagerie. Drainage percutané ou chirurgie.', 'Masse douloureuse de la fosse iliaque droite', 'Examens : Échographie ou scanner : signes de ramollissement
Traitement : Drainage percutané ; Incision de Jalaguier', 'Échographie ou scanner : signes de ramollissement', 'Drainage percutané ; Incision de Jalaguier', 'Plastron appendiculaire ; Abcès périvésiculaire ; Péritonite appendiculaire'),
    ('Appendicite', 'Appendicite rétro-cæcale', 'Forme clinique', NULL, 'Appendice derrière le cæcum : douleurs lombaires et psoïtis. Simule une colique néphrétique.', 'Psoïtis ; Douleurs lombaires', NULL, NULL, NULL, 'Appendicite pelvienne ; Appendicite sous-hépatique ; Colique néphrétique'),
    ('Appendicite', 'Appendicite pelvienne', 'Forme clinique', NULL, 'Appendice dans le pelvis : douleur latéro-rectale au toucher rectal. Simule une salpingite ou une infection urinaire.', 'Douleur latéro-rectale droite ; Signe de l''obturateur', NULL, NULL, NULL, 'Appendicite rétro-cæcale ; Appendicite méso-cæliaque ; Salpingite'),
    ('Appendicite', 'Appendicite sous-hépatique', 'Forme clinique', NULL, 'Appendice sous le foie. Simule une cholécystite aiguë ou un ulcère perforé.', '', NULL, NULL, NULL, 'Appendicite rétro-cæcale ; Appendicite pelvienne ; Signe de Murphy'),
    ('Appendicite', 'Appendicite méso-cæliaque', 'Forme clinique', NULL, 'Appendice au milieu des anses. Tableau d''occlusion fébrile du grêle.', 'Occlusion fébrile du grêle', NULL, NULL, NULL, 'Appendicite pelvienne ; Forme asthénique ; Iléus réflexe'),
    ('Appendicite', 'Appendicite du vieillard', 'Forme clinique', NULL, 'Signes pariétaux discrets ou absents, tableau sub-occlusif, signes généraux de gravité.', 'Signes pariétaux moins francs, parfois absents ; Tableau sub-occlusif ; Signes généraux de gravité', NULL, NULL, NULL, 'Appendicite de la femme enceinte ; Forme asthénique ; Appendicite méso-cæliaque'),
    ('Appendicite', 'Appendicite de la femme enceinte', 'Forme clinique', NULL, 'Signes déplacés en haut et en arrière par l''utérus. Peut simuler une infection urinaire.', 'Signes identiques mais transposés en haut et en arrière, dans le flanc ; Allure initiale d''infection urinaire', NULL, NULL, NULL, 'Appendicite du vieillard ; Appendicite rétro-cæcale ; Grossesse extra-utérine'),
    ('Appendicite', 'Salpingite', 'Différentiel', NULL, 'Infection génitale haute. Diagnostic différentiel de l''appendicite pelvienne chez la femme.', '', NULL, NULL, NULL, 'Grossesse extra-utérine ; Péritonite d''origine génitale ; Appendicite pelvienne'),
    ('Appendicite', 'Grossesse extra-utérine', 'Différentiel', NULL, 'Urgence gynécologique à éliminer devant une douleur de la fosse iliaque droite chez la femme jeune.', '', NULL, NULL, NULL, 'Salpingite ; Appendicite de la femme enceinte ; Colique néphrétique'),
    ('Appendicite', 'Colique néphrétique', 'Différentiel', NULL, 'Douleur lombaire d''origine urinaire. Diagnostic différentiel de la forme rétro-cæcale.', '', NULL, NULL, NULL, 'Colique hépatique ; Appendicite rétro-cæcale ; Grossesse extra-utérine'),
    ('Appendicite', 'Adénolymphite mésentérique', 'Différentiel', NULL, 'Inflammation des ganglions du mésentère. Découverte à l''intervention, devant un appendice sain.', '', NULL, NULL, NULL, 'Diverticule de Meckel ; Maladie de Crohn ; Salpingite'),
    ('Appendicite', 'Diverticule de Meckel', 'Différentiel', NULL, 'Diverticule du grêle dont l''inflammation simule l''appendicite. Diagnostic peropératoire.', '', NULL, NULL, NULL, 'Adénolymphite mésentérique ; Maladie de Crohn ; Tumeur carcinoïde'),
    ('Appendicite', 'Maladie de Crohn', 'Différentiel', NULL, 'Iléite terminale en poussée, qui simule l''appendicite. Parfois découverte à l''intervention.', '', NULL, NULL, NULL, 'Adénolymphite mésentérique ; Diverticule de Meckel ; Tumeur carcinoïde'),
    ('Appendicite', 'Syndrome du cinquième jour', 'Complication postopératoire', NULL, 'Complication de l''enfant opéré : fièvre, signes sub-occlusifs, iléus régional. Petit foyer résiduel au moignon.', 'Ascension thermique ; Signes sub-occlusifs', 'Examens : Radiographie : iléus régional', 'Radiographie : iléus régional', NULL, 'Péritonite postopératoire ; Fistule stercorale ; Occlusion sur bride'),
    ('Appendicite', 'Fistule stercorale', 'Complication postopératoire', NULL, 'Écoulement de selles par la plaie ou le drain après appendicectomie. Complication précoce.', '', NULL, NULL, NULL, 'Fistule biliaire externe ; Syndrome du cinquième jour ; Péritonite postopératoire'),
    ('Appendicite', 'Occlusion sur bride', 'Complication postopératoire', NULL, 'Complication tardive : une adhérence postopératoire étrangle l''intestin.', '', NULL, NULL, NULL, 'Iléus biliaire ; Syndrome du cinquième jour ; Iléus réflexe'),
    ('Péritonite', 'Péritonite aiguë généralisée', 'Principal', 'Perforation d''organe creux ; Iléus réflexe ; Troisième secteur', 'Inflammation aiguë de tout le péritoine, le plus souvent par perforation d''un organe creux. Diagnostic clinique, urgence chirurgicale avec réanimation.', 'Arrêt des matières et des gaz ; Hoquet ; Irradiation scapulaire ; Faciès crispé et terreux ; Ventre immobile ; Contracture abdominale ; Cri du Douglas', 'Examens : Pneumopéritoine ; Niveaux hydro-aériques ; Grisaille diffuse ; Épanchement péritonéal ; Radiographie du thorax debout ; Lipasémie
Traitement : Aspiration gastrique ; Toilette péritonéale ; Laparotomie médiane', 'Pneumopéritoine ; Niveaux hydro-aériques ; Grisaille diffuse ; Épanchement péritonéal ; Radiographie du thorax debout ; Lipasémie', 'Aspiration gastrique ; Toilette péritonéale ; Laparotomie médiane', 'Infarctus entéro-mésentérique ; Pancréatite aiguë ; Infarctus du myocarde'),
    ('Péritonite', 'Perforation d''ulcère gastroduodénal', 'Forme étiologique', 'Péritonite chimique', 'Deuxième cause. Ulcère connu ou prise d''AINS, douleur en coup de poignard, pneumopéritoine dans 50 à 75 % des cas.', 'Douleur en coup de poignard ; Contracture abdominale', 'Examens : Pneumopéritoine ; Radiographie du thorax debout
Traitement : Suture de l''ulcère', 'Pneumopéritoine ; Radiographie du thorax debout', 'Suture de l''ulcère', 'Péritonite appendiculaire ; Péritonite biliaire ; Péritonite d''origine colique'),
    ('Péritonite', 'Péritonite appendiculaire', 'Forme étiologique', NULL, 'Cause fréquente, sujet jeune. Douleur de la fosse iliaque droite qui se généralise, sans pneumopéritoine.', 'Douleur de la fosse iliaque droite ; Contracture abdominale', 'Examens : Pas de pneumopéritoine à l''ASP ; Échographie et scanner le plus souvent demandés
Traitement : Appendicectomie ; Laparotomie médiane ; Toilette péritonéale', 'Pas de pneumopéritoine à l''ASP ; Échographie et scanner le plus souvent demandés', 'Appendicectomie ; Laparotomie médiane ; Toilette péritonéale', 'Perforation d''ulcère gastroduodénal ; Péritonite biliaire ; Plastron appendiculaire'),
    ('Péritonite', 'Péritonite d''origine colique', 'Forme étiologique', NULL, 'Très septique, donc grave. Diverticule, tumeur perforée ou volvulus du sigmoïde.', '', 'Traitement : Intervention de Hartmann ; Double stomie', NULL, 'Intervention de Hartmann ; Double stomie', 'Perforation diastatique du cæcum ; Péritonite appendiculaire ; Péritonite d''origine génitale'),
    ('Péritonite', 'Perforation diastatique du cæcum', 'Forme étiologique', NULL, 'Le cæcum se rompt à distance d''une tumeur du côlon. Colectomie avec iléostomie.', '', NULL, NULL, NULL, 'Péritonite d''origine colique ; Perforation d''organe creux ; Intervention de Hartmann'),
    ('Péritonite', 'Péritonite biliaire', 'Forme étiologique', 'Pyocholécyste', 'Rupture d''un pyocholécyste. Femme obèse de plus de 50 ans, douleur de l''hypochondre droit qui se généralise.', 'Douleur de l''hypochondre droit qui se généralise ; Sub-ictère possible', 'Examens : Diagnostic posé par l''échographie
Traitement : Cholécystectomie', 'Diagnostic posé par l''échographie', 'Cholécystectomie', 'Péritonite appendiculaire ; Perforation d''ulcère gastroduodénal ; Pyocholécyste'),
    ('Péritonite', 'Péritonite d''origine génitale', 'Forme étiologique', NULL, 'Femme jeune. Touchers pelviens très douloureux, diagnostic difficile avant l''exploration.', 'Douleur à la mobilisation du col utérin ; Touchers pelviens très douloureux', NULL, NULL, NULL, 'Salpingite ; Péritonite d''origine colique ; Appendicite pelvienne'),
    ('Péritonite', 'Péritonite primitive', 'Forme étiologique', NULL, 'Sans perforation : les germes arrivent par le sang (pneumocoque, bacille de Koch). Moins de 1 % des péritonites.', '', NULL, NULL, NULL, 'Péritonite postopératoire ; Perforation d''organe creux ; Péritonite chimique'),
    ('Péritonite', 'Péritonite chimique', 'Stade évolutif', NULL, 'Début de la perforation d''ulcère : liquide irritant, avant la contamination bactérienne.', '', NULL, NULL, NULL, 'Péritonite primitive ; Péritonite biliaire ; Perforation d''ulcère gastroduodénal'),
    ('Péritonite', 'Péritonite postopératoire', 'Forme clinique', NULL, 'Grave et difficile à reconnaître : retard de transit, suintement de la plaie, liquide digestif dans le drain.', 'Arrêt ou retard du transit ; Suintement de la plaie ; Liquide digestif par le drain ; Éviscération ; Altération inexpliquée de l''état général', NULL, NULL, NULL, 'Péritonite primitive ; Syndrome du cinquième jour ; Fistule stercorale'),
    ('Péritonite', 'Forme asthénique', 'Forme clinique', NULL, 'Péritonite négligée, sujet âgé, immunodéprimé ou sous corticoïdes. Tableau d''occlusion fébrile.', 'Tableau d''occlusion fébrile', NULL, NULL, NULL, 'Forme toxique ; Appendicite du vieillard ; Appendicite méso-cæliaque'),
    ('Péritonite', 'Forme toxique', 'Forme clinique', NULL, 'Signes généraux au premier plan, peu de signes locaux. Grave.', 'Marbrures ; Signes généraux au premier plan ; Peu de signes locaux', NULL, NULL, NULL, 'Forme asthénique ; Choc septique ; Cholécystite gangréneuse'),
    ('Péritonite', 'Choc septique', 'Complication', NULL, 'Complication d''aggravation rapide : marbrures, tachycardie, hypotension. Mène à la défaillance polyviscérale.', 'Marbrures ; Cyanose ; Tachycardie ; Hypotension artérielle', NULL, NULL, NULL, 'Forme toxique ; Pyléphlébite ; Troisième secteur'),
    ('Péritonite', 'Pyléphlébite', 'Complication', NULL, 'Thrombose septique des vaisseaux mésentériques et de la veine porte.', '', NULL, NULL, NULL, 'Choc septique ; Infarctus entéro-mésentérique ; Forme toxique'),
    ('Péritonite', 'Infarctus entéro-mésentérique', 'Différentiel', NULL, 'Ischémie de l''intestin. Diagnostic différentiel chirurgical de la péritonite.', '', NULL, NULL, NULL, 'Infarctus du myocarde ; Pancréatite aiguë ; Pyléphlébite'),
    ('Péritonite', 'Infarctus du myocarde', 'Différentiel', NULL, 'Peut donner une douleur épigastrique. Diagnostic différentiel médical.', 'Douleur épigastrique', NULL, NULL, NULL, 'Infarctus entéro-mésentérique ; Pancréatite aiguë ; Douleur en coup de poignard'),
    ('Péritonite', 'Pancréatite aiguë', 'Différentiel', NULL, 'Diagnostic différentiel médical, écarté par la lipasémie.', '', 'Examens : Lipasémie', 'Lipasémie', NULL, 'Lipasémie ; Infarctus du myocarde ; Perforation d''ulcère gastroduodénal'),
    ('Cholécystite', 'Cholécystite aiguë lithiasique', 'Principal', 'Calcul enclavé dans le canal cystique', 'Inflammation aiguë de la vésicule biliaire par obstruction du canal cystique. Terrain : femme de plus de 50 ans, obèse. Traitement chirurgical encadré par des antibiotiques.', 'Colique hépatique ; Irradiation postérieure ; Fièvre avec frissons ; Signe de Murphy ; Défense de l''hypochondre droit ; Grosse vésicule palpable', 'Examens : Échographie abdominale ; Paroi vésiculaire épaissie ; Murphy échographique ; Épanchement périvésiculaire ; Sludge ; Bilan hépatique normal ; Hémocultures ; Hyperleucocytose à polynucléaires neutrophiles
Traitement : Cholécystectomie ; Drainage percutané de la vésicule ; Sphinctérotomie endoscopique', 'Échographie abdominale ; Paroi vésiculaire épaissie ; Murphy échographique ; Épanchement périvésiculaire ; Sludge ; Bilan hépatique normal ; Hémocultures ; Hyperleucocytose à polynucléaires neutrophiles', 'Cholécystectomie ; Drainage percutané de la vésicule ; Sphinctérotomie endoscopique', 'Angiocholite ; Appendicite sous-hépatique ; Perforation d''ulcère gastroduodénal'),
    ('Cholécystite', 'Hydrocholécyste', 'Stade évolutif', NULL, 'Premier stade : paroi œdémateuse et inflammatoire, bile encore stérile.', '', NULL, NULL, NULL, 'Pyocholécyste ; Cholécystite gangréneuse ; Appendicite catarrhale'),
    ('Cholécystite', 'Pyocholécyste', 'Stade évolutif', NULL, 'Deuxième stade : la bile s''infecte par des germes intestinaux. Sa rupture donne la péritonite biliaire.', '', NULL, NULL, NULL, 'Hydrocholécyste ; Appendicite suppurée ; Péritonite biliaire'),
    ('Cholécystite', 'Cholécystite gangréneuse', 'Stade évolutif', NULL, 'Nécrose ischémique de la paroi, germes anaérobies. Évolue vers la péritonite.', 'Syndrome infectieux majoré', NULL, NULL, NULL, 'Cholécystite emphysémateuse ; Appendicite gangreneuse ; Pyocholécyste'),
    ('Cholécystite', 'Cholécystite alithiasique', 'Forme clinique', 'Sludge', 'Sans calcul : stase (jeûne prolongé, nutrition parentérale) ou ischémie (choc). Patients de réanimation.', '', NULL, NULL, NULL, 'Sludge ; Cholécystite emphysémateuse ; Cholécystite gangréneuse'),
    ('Cholécystite', 'Cholécystite emphysémateuse', 'Forme clinique', NULL, 'Forme rare et grave, avec du gaz dans la paroi vésiculaire.', '', 'Examens : Pneumocholécyste', 'Pneumocholécyste', NULL, 'Cholécystite gangréneuse ; Pneumocholécyste ; Cholécystite alithiasique'),
    ('Cholécystite', 'Vésicule scléro-atrophique', 'Forme clinique', NULL, 'Cholécystite chronique : vésicule petite, rétractée, à paroi épaissie.', '', NULL, NULL, NULL, 'Vésicule porcelaine ; Calculo-cancer ; Grosse vésicule palpable'),
    ('Cholécystite', 'Vésicule porcelaine', 'Forme clinique', NULL, 'Calcification diffuse de la paroi vésiculaire, visible à la radiographie.', '', 'Examens : Radiographie : calcification diffuse de la paroi vésiculaire', 'Radiographie : calcification diffuse de la paroi vésiculaire', NULL, 'Vésicule scléro-atrophique ; Calculo-cancer ; Pneumocholécyste'),
    ('Cholécystite', 'Calculo-cancer', 'Complication', NULL, 'Cancer de la vésicule sur lithiase ancienne. Évolution des formes chroniques.', '', NULL, NULL, NULL, 'Vésicule porcelaine ; Vésicule scléro-atrophique ; Tumeur carcinoïde'),
    ('Cholécystite', 'Abcès périvésiculaire', 'Complication', NULL, 'Collection autour de la vésicule : les signes cliniques s''accentuent. Péritonite localisée.', 'Accentuation des signes cliniques', 'Examens : Épanchement périvésiculaire', 'Épanchement périvésiculaire', NULL, 'Abcès appendiculaire ; Plastron appendiculaire ; Épanchement périvésiculaire'),
    ('Cholécystite', 'Fistule cholécysto-duodénale', 'Complication', NULL, 'La vésicule s''ouvre dans le duodénum. Un calcul peut y passer et donner un iléus biliaire.', '', NULL, NULL, NULL, 'Iléus biliaire ; Fistule stercorale ; Syndrome de Mirizzi'),
    ('Cholécystite', 'Iléus biliaire', 'Complication', NULL, 'Occlusion intestinale par un calcul passé dans l''intestin à travers une fistule.', '', NULL, NULL, NULL, 'Fistule cholécysto-duodénale ; Occlusion sur bride ; Iléus réflexe'),
    ('Cholécystite', 'Syndrome de Mirizzi', 'Complication', NULL, 'Un calcul du collet ou du cystique comprime la voie biliaire principale : cholécystite avec ictère.', 'Ictère ; Tableau de cholécystite aiguë', NULL, NULL, NULL, 'Angiocholite ; Ictère ; Fistule cholécysto-duodénale'),
    ('Cholécystite', 'Angiocholite', 'Différentiel', NULL, 'Infection de la voie biliaire principale. Diagnostic différentiel, et évolution possible du Mirizzi.', 'Ictère', NULL, NULL, NULL, 'Syndrome de Mirizzi ; Ictère ; Pyocholécyste'),
    ('Cholécystite', 'Fistule biliaire externe', 'Complication postopératoire', NULL, 'Fuite de bile après cholécystectomie : lâchage du cystique, canal aberrant ou plaie de la voie biliaire.', '', NULL, NULL, NULL, 'Fistule stercorale ; Péritonite postopératoire ; Fistule cholécysto-duodénale');
UPDATE carte_medicale c
    JOIN specialite s ON s.id = c.specialite_id AND s.branche_id = @b
    JOIN tmp_carte t ON t.theme = s.nom AND t.nom = c.nom
    SET c.categorie = t.categorie, c.contexte = t.contexte, c.definition = t.definition,
        c.signes_cliniques = t.signes_cliniques, c.resume = t.resume,
        c.examens_paracliniques = t.examens_paracliniques, c.traitement = t.traitement, c.mots_voisins = t.mots_voisins;
INSERT INTO carte_medicale (enseignant_id, specialite_id, nom, categorie, contexte, definition, signes_cliniques,
                            resume, examens_paracliniques, traitement, mots_voisins)
    SELECT @e, s.id, t.nom, t.categorie, t.contexte, t.definition, t.signes_cliniques,
           t.resume, t.examens_paracliniques, t.traitement, t.mots_voisins
    FROM tmp_carte t JOIN specialite s ON s.nom = t.theme AND s.branche_id = @b
    WHERE NOT EXISTS (SELECT 1 FROM carte_medicale c WHERE c.nom = t.nom AND c.specialite_id = s.id);

-- ----- Diagnostics différentiels : 137 liens (Mots voisins qui sont aussi des diagnostics) -----
DROP TEMPORARY TABLE IF EXISTS tmp_lien;
CREATE TEMPORARY TABLE tmp_lien (carte VARCHAR(150), differentiel VARCHAR(150));
INSERT INTO tmp_lien VALUES
    ('Abcès appendiculaire', 'Abcès périvésiculaire'),
    ('Abcès appendiculaire', 'Plastron appendiculaire'),
    ('Abcès appendiculaire', 'Péritonite appendiculaire'),
    ('Abcès périvésiculaire', 'Abcès appendiculaire'),
    ('Abcès périvésiculaire', 'Plastron appendiculaire'),
    ('Adénolymphite mésentérique', 'Diverticule de Meckel'),
    ('Adénolymphite mésentérique', 'Maladie de Crohn'),
    ('Adénolymphite mésentérique', 'Salpingite'),
    ('Angiocholite', 'Pyocholécyste'),
    ('Angiocholite', 'Syndrome de Mirizzi'),
    ('Appendicite aiguë', 'Cholécystite aiguë lithiasique'),
    ('Appendicite aiguë', 'Péritonite appendiculaire'),
    ('Appendicite aiguë', 'Salpingite'),
    ('Appendicite catarrhale', 'Appendicite gangreneuse'),
    ('Appendicite catarrhale', 'Appendicite suppurée'),
    ('Appendicite catarrhale', 'Hydrocholécyste'),
    ('Appendicite de la femme enceinte', 'Appendicite du vieillard'),
    ('Appendicite de la femme enceinte', 'Appendicite rétro-cæcale'),
    ('Appendicite de la femme enceinte', 'Grossesse extra-utérine'),
    ('Appendicite du vieillard', 'Appendicite de la femme enceinte'),
    ('Appendicite du vieillard', 'Appendicite méso-cæliaque'),
    ('Appendicite du vieillard', 'Forme asthénique'),
    ('Appendicite gangreneuse', 'Appendicite suppurée'),
    ('Appendicite gangreneuse', 'Cholécystite gangréneuse'),
    ('Appendicite gangreneuse', 'Péritonite appendiculaire'),
    ('Appendicite méso-cæliaque', 'Appendicite pelvienne'),
    ('Appendicite méso-cæliaque', 'Forme asthénique'),
    ('Appendicite pelvienne', 'Appendicite méso-cæliaque'),
    ('Appendicite pelvienne', 'Appendicite rétro-cæcale'),
    ('Appendicite pelvienne', 'Salpingite'),
    ('Appendicite rétro-cæcale', 'Appendicite pelvienne'),
    ('Appendicite rétro-cæcale', 'Appendicite sous-hépatique'),
    ('Appendicite rétro-cæcale', 'Colique néphrétique'),
    ('Appendicite sous-hépatique', 'Appendicite pelvienne'),
    ('Appendicite sous-hépatique', 'Appendicite rétro-cæcale'),
    ('Appendicite suppurée', 'Appendicite catarrhale'),
    ('Appendicite suppurée', 'Appendicite gangreneuse'),
    ('Appendicite suppurée', 'Pyocholécyste'),
    ('Calculo-cancer', 'Vésicule porcelaine'),
    ('Calculo-cancer', 'Vésicule scléro-atrophique'),
    ('Choc septique', 'Forme toxique'),
    ('Choc septique', 'Pyléphlébite'),
    ('Cholécystite aiguë lithiasique', 'Angiocholite'),
    ('Cholécystite aiguë lithiasique', 'Appendicite sous-hépatique'),
    ('Cholécystite aiguë lithiasique', 'Perforation d''ulcère gastroduodénal'),
    ('Cholécystite alithiasique', 'Cholécystite emphysémateuse'),
    ('Cholécystite alithiasique', 'Cholécystite gangréneuse'),
    ('Cholécystite emphysémateuse', 'Cholécystite alithiasique'),
    ('Cholécystite emphysémateuse', 'Cholécystite gangréneuse'),
    ('Cholécystite gangréneuse', 'Appendicite gangreneuse'),
    ('Cholécystite gangréneuse', 'Cholécystite emphysémateuse'),
    ('Cholécystite gangréneuse', 'Pyocholécyste'),
    ('Colique néphrétique', 'Appendicite rétro-cæcale'),
    ('Colique néphrétique', 'Grossesse extra-utérine'),
    ('Diverticule de Meckel', 'Adénolymphite mésentérique'),
    ('Diverticule de Meckel', 'Maladie de Crohn'),
    ('Fistule biliaire externe', 'Fistule cholécysto-duodénale'),
    ('Fistule biliaire externe', 'Fistule stercorale'),
    ('Fistule biliaire externe', 'Péritonite postopératoire'),
    ('Fistule cholécysto-duodénale', 'Fistule stercorale'),
    ('Fistule cholécysto-duodénale', 'Iléus biliaire'),
    ('Fistule cholécysto-duodénale', 'Syndrome de Mirizzi'),
    ('Fistule stercorale', 'Fistule biliaire externe'),
    ('Fistule stercorale', 'Péritonite postopératoire'),
    ('Fistule stercorale', 'Syndrome du cinquième jour'),
    ('Forme asthénique', 'Appendicite du vieillard'),
    ('Forme asthénique', 'Appendicite méso-cæliaque'),
    ('Forme asthénique', 'Forme toxique'),
    ('Forme toxique', 'Choc septique'),
    ('Forme toxique', 'Cholécystite gangréneuse'),
    ('Forme toxique', 'Forme asthénique'),
    ('Grossesse extra-utérine', 'Appendicite de la femme enceinte'),
    ('Grossesse extra-utérine', 'Colique néphrétique'),
    ('Grossesse extra-utérine', 'Salpingite'),
    ('Hydrocholécyste', 'Appendicite catarrhale'),
    ('Hydrocholécyste', 'Cholécystite gangréneuse'),
    ('Hydrocholécyste', 'Pyocholécyste'),
    ('Iléus biliaire', 'Fistule cholécysto-duodénale'),
    ('Iléus biliaire', 'Occlusion sur bride'),
    ('Infarctus du myocarde', 'Infarctus entéro-mésentérique'),
    ('Infarctus du myocarde', 'Pancréatite aiguë'),
    ('Infarctus entéro-mésentérique', 'Infarctus du myocarde'),
    ('Infarctus entéro-mésentérique', 'Pancréatite aiguë'),
    ('Infarctus entéro-mésentérique', 'Pyléphlébite'),
    ('Maladie de Crohn', 'Adénolymphite mésentérique'),
    ('Maladie de Crohn', 'Diverticule de Meckel'),
    ('Occlusion sur bride', 'Iléus biliaire'),
    ('Occlusion sur bride', 'Syndrome du cinquième jour'),
    ('Pancréatite aiguë', 'Infarctus du myocarde'),
    ('Pancréatite aiguë', 'Perforation d''ulcère gastroduodénal'),
    ('Perforation d''ulcère gastroduodénal', 'Péritonite appendiculaire'),
    ('Perforation d''ulcère gastroduodénal', 'Péritonite biliaire'),
    ('Perforation d''ulcère gastroduodénal', 'Péritonite d''origine colique'),
    ('Perforation diastatique du cæcum', 'Péritonite d''origine colique'),
    ('Plastron appendiculaire', 'Abcès appendiculaire'),
    ('Plastron appendiculaire', 'Abcès périvésiculaire'),
    ('Pyléphlébite', 'Choc septique'),
    ('Pyléphlébite', 'Forme toxique'),
    ('Pyléphlébite', 'Infarctus entéro-mésentérique'),
    ('Pyocholécyste', 'Appendicite suppurée'),
    ('Pyocholécyste', 'Hydrocholécyste'),
    ('Pyocholécyste', 'Péritonite biliaire'),
    ('Péritonite aiguë généralisée', 'Infarctus du myocarde'),
    ('Péritonite aiguë généralisée', 'Infarctus entéro-mésentérique'),
    ('Péritonite aiguë généralisée', 'Pancréatite aiguë'),
    ('Péritonite appendiculaire', 'Perforation d''ulcère gastroduodénal'),
    ('Péritonite appendiculaire', 'Plastron appendiculaire'),
    ('Péritonite appendiculaire', 'Péritonite biliaire'),
    ('Péritonite biliaire', 'Perforation d''ulcère gastroduodénal'),
    ('Péritonite biliaire', 'Pyocholécyste'),
    ('Péritonite biliaire', 'Péritonite appendiculaire'),
    ('Péritonite chimique', 'Perforation d''ulcère gastroduodénal'),
    ('Péritonite chimique', 'Péritonite biliaire'),
    ('Péritonite chimique', 'Péritonite primitive'),
    ('Péritonite d''origine colique', 'Perforation diastatique du cæcum'),
    ('Péritonite d''origine colique', 'Péritonite appendiculaire'),
    ('Péritonite d''origine colique', 'Péritonite d''origine génitale'),
    ('Péritonite d''origine génitale', 'Appendicite pelvienne'),
    ('Péritonite d''origine génitale', 'Péritonite d''origine colique'),
    ('Péritonite d''origine génitale', 'Salpingite'),
    ('Péritonite postopératoire', 'Fistule stercorale'),
    ('Péritonite postopératoire', 'Péritonite primitive'),
    ('Péritonite postopératoire', 'Syndrome du cinquième jour'),
    ('Péritonite primitive', 'Péritonite chimique'),
    ('Péritonite primitive', 'Péritonite postopératoire'),
    ('Salpingite', 'Appendicite pelvienne'),
    ('Salpingite', 'Grossesse extra-utérine'),
    ('Salpingite', 'Péritonite d''origine génitale'),
    ('Syndrome de Mirizzi', 'Angiocholite'),
    ('Syndrome de Mirizzi', 'Fistule cholécysto-duodénale'),
    ('Syndrome du cinquième jour', 'Fistule stercorale'),
    ('Syndrome du cinquième jour', 'Occlusion sur bride'),
    ('Syndrome du cinquième jour', 'Péritonite postopératoire'),
    ('Vésicule porcelaine', 'Calculo-cancer'),
    ('Vésicule porcelaine', 'Vésicule scléro-atrophique'),
    ('Vésicule scléro-atrophique', 'Calculo-cancer'),
    ('Vésicule scléro-atrophique', 'Vésicule porcelaine');
INSERT IGNORE INTO carte_differentiel (carte_id, differentiel_id)
    SELECT x.id, y.id FROM tmp_lien l
    JOIN carte_medicale x ON x.nom = l.carte
    JOIN carte_medicale y ON y.nom = l.differentiel
    JOIN specialite sx ON sx.id = x.specialite_id AND sx.branche_id = @b
    JOIN specialite sy ON sy.id = y.specialite_id AND sy.branche_id = @b
    WHERE sx.nom IN ('Appendicite', 'Péritonite', 'Cholécystite') AND sy.nom IN ('Appendicite', 'Péritonite', 'Cholécystite');

-- ----- Feuille « Mots » : 113 mots -----
INSERT INTO mot (chapitre, categorie, mot, fiche, hors_cours) VALUES
    ('Appendicite', 'Causes et lésions', 'Obstruction appendiculaire', 'Mécanisme habituel de l''appendicite : la lumière se bouche, la pression monte, les germes pullulent.', 0),
    ('Appendicite', 'Causes et lésions', 'Stercolithe', 'Concrétion fécale qui obstrue l''appendice. Peut se voir à l''ASP et à l''échographie.', 0),
    ('Appendicite', 'Causes et lésions', 'Appendicite catarrhale', 'Premier stade : appendice rouge, turgescent, congestif. Mortalité de 0,01 %.', 0),
    ('Appendicite', 'Causes et lésions', 'Appendicite suppurée', 'Stade abcédé : micro-abcès dans la paroi, inflammation autour de l''appendice. Mortalité de 0,7 %.', 0),
    ('Appendicite', 'Causes et lésions', 'Appendicite gangreneuse', 'Nécrose suppurée de toute la paroi. Rare, elle conduit à la perforation.', 0),
    ('Appendicite', 'Causes et lésions', 'Tumeur carcinoïde', 'Tumeur de l''appendice, qui peut l''obstruer. Raison d''examiner toute pièce d''appendicectomie en anatomopathologie.', 0),
    ('Appendicite', 'Signes fonctionnels et généraux', 'Douleur de la fosse iliaque droite', 'Maître symptôme. Brutale ou rapidement progressive, elle débute parfois à l''épigastre.', 0),
    ('Appendicite', 'Signes fonctionnels et généraux', 'Fébricule', 'Température de 37,5 à 38 °C. Rarement plus de 38,5 °C dans l''appendicite simple.', 0),
    ('Appendicite', 'Signes fonctionnels et généraux', 'Langue saburrale', 'Langue chargée. Signe général présent dans l''appendicite comme dans la cholécystite.', 0),
    ('Appendicite', 'Examen physique', 'Point de McBurney', 'Point de la fosse iliaque droite où la palpation réveille la douleur de l''appendicite.', 0),
    ('Appendicite', 'Examen physique', 'Signe de Blumberg', 'Douleur vive à la décompression brusque de la fosse iliaque droite. Signe d''irritation péritonéale.', 0),
    ('Appendicite', 'Examen physique', 'Signe de Rovsing', 'La pression de la fosse iliaque gauche réveille la douleur à droite.', 0),
    ('Appendicite', 'Examen physique', 'Défense de la fosse iliaque droite', 'Réaction localisée de la paroi à la palpation. Signe de l''appendicite non compliquée.', 0),
    ('Appendicite', 'Examen physique', 'Psoïtis', 'Douleur à l''extension de la cuisse droite : l''appendice touche le psoas. Signe de la forme rétro-cæcale.', 0),
    ('Appendicite', 'Examen physique', 'Signe de l''obturateur', 'Douleur à la rotation interne de la cuisse fléchie. Oriente vers un appendice pelvien.', 1),
    ('Appendicite', 'Examen physique', 'Douleur latéro-rectale droite', 'Douleur au toucher rectal, à droite ou au Douglas. Nette dans la forme pelvienne.', 0),
    ('Appendicite', 'Formes cliniques', 'Plastron appendiculaire', 'Péritonite localisée : empâtement et masse douloureuse de la fosse iliaque droite. Antibiotiques d''abord, appendicectomie différée à 6 mois.', 0),
    ('Appendicite', 'Formes cliniques', 'Abcès appendiculaire', 'Collection autour de l''appendice, avec signes de ramollissement à l''imagerie. Drainage percutané ou chirurgie.', 0),
    ('Appendicite', 'Formes cliniques', 'Appendicite rétro-cæcale', 'Appendice derrière le cæcum : douleurs lombaires et psoïtis. Simule une colique néphrétique.', 0),
    ('Appendicite', 'Formes cliniques', 'Appendicite pelvienne', 'Appendice dans le pelvis : douleur latéro-rectale au toucher rectal. Simule une salpingite ou une infection urinaire.', 0),
    ('Appendicite', 'Formes cliniques', 'Appendicite sous-hépatique', 'Appendice sous le foie. Simule une cholécystite aiguë ou un ulcère perforé.', 0),
    ('Appendicite', 'Formes cliniques', 'Appendicite méso-cæliaque', 'Appendice au milieu des anses. Tableau d''occlusion fébrile du grêle.', 0),
    ('Appendicite', 'Formes cliniques', 'Appendicite du vieillard', 'Signes pariétaux discrets ou absents, tableau sub-occlusif, signes généraux de gravité.', 0),
    ('Appendicite', 'Formes cliniques', 'Appendicite de la femme enceinte', 'Signes déplacés en haut et en arrière par l''utérus. Peut simuler une infection urinaire.', 0),
    ('Appendicite', 'Examens', 'Hyperleucocytose à polynucléaires neutrophiles', 'Présente dans 80 à 85 % des appendicites. Commune aux trois chapitres.', 0),
    ('Appendicite', 'Examens', 'Appendice incompressible', 'Signe échographique : appendice de 6 mm ou plus, sans péristaltisme.', 0),
    ('Appendicite', 'Diagnostics différentiels', 'Salpingite', 'Infection génitale haute. Diagnostic différentiel de l''appendicite pelvienne chez la femme.', 0),
    ('Appendicite', 'Diagnostics différentiels', 'Grossesse extra-utérine', 'Urgence gynécologique à éliminer devant une douleur de la fosse iliaque droite chez la femme jeune.', 0),
    ('Appendicite', 'Diagnostics différentiels', 'Colique néphrétique', 'Douleur lombaire d''origine urinaire. Diagnostic différentiel de la forme rétro-cæcale.', 0),
    ('Appendicite', 'Diagnostics différentiels', 'Adénolymphite mésentérique', 'Inflammation des ganglions du mésentère. Découverte à l''intervention, devant un appendice sain.', 0),
    ('Appendicite', 'Diagnostics différentiels', 'Diverticule de Meckel', 'Diverticule du grêle dont l''inflammation simule l''appendicite. Diagnostic peropératoire.', 0),
    ('Appendicite', 'Diagnostics différentiels', 'Maladie de Crohn', 'Iléite terminale en poussée, qui simule l''appendicite. Parfois découverte à l''intervention.', 0),
    ('Appendicite', 'Traitement et suites', 'Appendicectomie', 'Traitement de l''appendicite : toujours chirurgical quand le diagnostic est confirmé, en urgence.', 0),
    ('Appendicite', 'Traitement et suites', 'Incision de McBurney', 'Voie d''abord de l''appendicite simple, en fosse iliaque droite.', 0),
    ('Appendicite', 'Traitement et suites', 'Incision de Jalaguier', 'Incision iliaque large ou para-rectale. Choisie pour la péritonite localisée.', 0),
    ('Appendicite', 'Traitement et suites', 'Laparotomie médiane', 'Voie d''abord large de la péritonite généralisée. Permet la toilette et le drainage de tout l''abdomen.', 0),
    ('Appendicite', 'Traitement et suites', 'Drainage percutané', 'Évacuation d''un abcès intra-abdominal sous échographie, sans ouvrir.', 0),
    ('Appendicite', 'Traitement et suites', 'Syndrome du cinquième jour', 'Complication de l''enfant opéré : fièvre, signes sub-occlusifs, iléus régional. Petit foyer résiduel au moignon.', 0),
    ('Appendicite', 'Traitement et suites', 'Fistule stercorale', 'Écoulement de selles par la plaie ou le drain après appendicectomie. Complication précoce.', 0),
    ('Appendicite', 'Traitement et suites', 'Occlusion sur bride', 'Complication tardive : une adhérence postopératoire étrangle l''intestin.', 0),
    ('Péritonite', 'Causes et mécanismes', 'Perforation d''organe creux', 'Contamination « de dedans en dehors » : mécanisme principal des péritonites.', 0),
    ('Péritonite', 'Causes et mécanismes', 'Péritonite primitive', 'Sans perforation : les germes arrivent par le sang (pneumocoque, bacille de Koch). Moins de 1 % des péritonites.', 0),
    ('Péritonite', 'Causes et mécanismes', 'Péritonite chimique', 'Début de la perforation d''ulcère : liquide irritant, avant la contamination bactérienne.', 0),
    ('Péritonite', 'Causes et mécanismes', 'Iléus réflexe', 'L''intestin se paralyse au contact du péritoine enflammé : vomissements, stase, troisième secteur.', 0),
    ('Péritonite', 'Causes et mécanismes', 'Troisième secteur', 'Liquide séquestré dans l''intestin et le péritoine. Il cause l''hypovolémie.', 0),
    ('Péritonite', 'Formes étiologiques', 'Perforation d''ulcère gastroduodénal', 'Deuxième cause. Ulcère connu ou prise d''AINS, douleur en coup de poignard, pneumopéritoine dans 50 à 75 % des cas.', 0),
    ('Péritonite', 'Formes étiologiques', 'Péritonite appendiculaire', 'Cause fréquente, sujet jeune. Douleur de la fosse iliaque droite qui se généralise, sans pneumopéritoine.', 0),
    ('Péritonite', 'Formes étiologiques', 'Péritonite d''origine colique', 'Très septique, donc grave. Diverticule, tumeur perforée ou volvulus du sigmoïde.', 0),
    ('Péritonite', 'Formes étiologiques', 'Péritonite biliaire', 'Rupture d''un pyocholécyste. Femme obèse de plus de 50 ans, douleur de l''hypochondre droit qui se généralise.', 0),
    ('Péritonite', 'Formes étiologiques', 'Péritonite d''origine génitale', 'Femme jeune. Touchers pelviens très douloureux, diagnostic difficile avant l''exploration.', 0),
    ('Péritonite', 'Formes étiologiques', 'Perforation diastatique du cæcum', 'Le cæcum se rompt à distance d''une tumeur du côlon. Colectomie avec iléostomie.', 0),
    ('Péritonite', 'Formes étiologiques', 'Péritonite postopératoire', 'Grave et difficile à reconnaître : retard de transit, suintement de la plaie, liquide digestif dans le drain.', 0),
    ('Péritonite', 'Signes fonctionnels et généraux', 'Douleur en coup de poignard', 'Douleur épigastrique brutale de l''ulcère perforé, qui se généralise ensuite.', 0),
    ('Péritonite', 'Signes fonctionnels et généraux', 'Irradiation scapulaire', 'Douleur projetée vers l''épaule et le dos, par irritation du nerf phrénique.', 0),
    ('Péritonite', 'Signes fonctionnels et généraux', 'Hoquet', 'Signe associé de la péritonite, avec les vomissements.', 0),
    ('Péritonite', 'Signes fonctionnels et généraux', 'Arrêt des matières et des gaz', 'Traduit l''iléus réflexe. Parfois remplacé par une diarrhée.', 0),
    ('Péritonite', 'Signes fonctionnels et généraux', 'Faciès crispé et terreux', 'Visage de l''infection péritonéale grave. S''oppose à l''état général conservé de l''appendicite simple.', 0),
    ('Péritonite', 'Signes fonctionnels et généraux', 'Marbrures', 'Signe cutané du choc septique, avec cyanose, tachycardie et hypotension.', 0),
    ('Péritonite', 'Examen physique', 'Ventre immobile', 'À l''inspection, l''abdomen ne bouge plus.', 0),
    ('Péritonite', 'Examen physique', 'Contracture abdominale', 'Paroi dure, le « ventre de bois ». Signe majeur de la péritonite généralisée.', 0),
    ('Péritonite', 'Examen physique', 'Cri du Douglas', 'Douleur aiguë au cul-de-sac de Douglas lors des touchers pelviens.', 0),
    ('Péritonite', 'Examen physique', 'Douleur à la mobilisation du col utérin', 'Au toucher vaginal, oriente vers une péritonite d''origine génitale.', 0),
    ('Péritonite', 'Formes cliniques et complications', 'Forme asthénique', 'Péritonite négligée, sujet âgé, immunodéprimé ou sous corticoïdes. Tableau d''occlusion fébrile.', 0),
    ('Péritonite', 'Formes cliniques et complications', 'Forme toxique', 'Signes généraux au premier plan, peu de signes locaux. Grave.', 0),
    ('Péritonite', 'Formes cliniques et complications', 'Choc septique', 'Complication d''aggravation rapide : marbrures, tachycardie, hypotension. Mène à la défaillance polyviscérale.', 0),
    ('Péritonite', 'Formes cliniques et complications', 'Pyléphlébite', 'Thrombose septique des vaisseaux mésentériques et de la veine porte.', 0),
    ('Péritonite', 'Examens', 'Pneumopéritoine', 'Air libre dans le péritoine : croissant gazeux entre le diaphragme et le foie. Signe la perforation d''un organe creux.', 0),
    ('Péritonite', 'Examens', 'Niveaux hydro-aériques', 'Images d''iléus à l''ASP.', 0),
    ('Péritonite', 'Examens', 'Grisaille diffuse', 'Aspect de l''ASP dans la péritonite, décrit avec le pneumopéritoine et les niveaux hydro-aériques.', 0),
    ('Péritonite', 'Examens', 'Épanchement péritonéal', 'Liquide dans le péritoine à l''échographie. Échogène quand il est infecté.', 0),
    ('Péritonite', 'Examens', 'Radiographie du thorax debout', 'Cliché de face centré sur les coupoles, pour chercher le pneumopéritoine.', 0),
    ('Péritonite', 'Examens', 'Lipasémie', 'Dosée pour écarter une pancréatite aiguë, diagnostic différentiel.', 0),
    ('Péritonite', 'Diagnostics différentiels', 'Infarctus entéro-mésentérique', 'Ischémie de l''intestin. Diagnostic différentiel chirurgical de la péritonite.', 0),
    ('Péritonite', 'Diagnostics différentiels', 'Infarctus du myocarde', 'Peut donner une douleur épigastrique. Diagnostic différentiel médical.', 0),
    ('Péritonite', 'Diagnostics différentiels', 'Pancréatite aiguë', 'Diagnostic différentiel médical, écarté par la lipasémie.', 0),
    ('Péritonite', 'Traitement', 'Aspiration gastrique', 'Sonde gastrique en aspiration douce et continue. Geste de réanimation, avec le remplissage.', 0),
    ('Péritonite', 'Traitement', 'Toilette péritonéale', 'Lavage du péritoine. Temps commun à toute intervention pour péritonite, avec le prélèvement et le drainage.', 0),
    ('Péritonite', 'Traitement', 'Suture de l''ulcère', 'Geste de l''ulcère duodénal perforé, complété par le traitement d''Helicobacter pylori.', 0),
    ('Péritonite', 'Traitement', 'Intervention de Hartmann', 'Résection du côlon sans rétablir la continuité. Règle : jamais d''anastomose en milieu septique.', 0),
    ('Péritonite', 'Traitement', 'Double stomie', 'Les deux bouts du côlon sont abouchés à la peau (Bouilly-Volkmann). Autre solution sans anastomose.', 0),
    ('Cholécystite', 'Causes et lésions', 'Calcul enclavé dans le canal cystique', 'Cause de 90 % des cholécystites. L''obstruction dure plus de 6 heures.', 0),
    ('Cholécystite', 'Causes et lésions', 'Sludge', 'Boue biliaire due à la stase. Favorise l''infection de la vésicule.', 0),
    ('Cholécystite', 'Causes et lésions', 'Hydrocholécyste', 'Premier stade : paroi œdémateuse et inflammatoire, bile encore stérile.', 0),
    ('Cholécystite', 'Causes et lésions', 'Pyocholécyste', 'Deuxième stade : la bile s''infecte par des germes intestinaux. Sa rupture donne la péritonite biliaire.', 0),
    ('Cholécystite', 'Causes et lésions', 'Cholécystite gangréneuse', 'Nécrose ischémique de la paroi, germes anaérobies. Évolue vers la péritonite.', 0),
    ('Cholécystite', 'Causes et lésions', 'Cholécystite alithiasique', 'Sans calcul : stase (jeûne prolongé, nutrition parentérale) ou ischémie (choc). Patients de réanimation.', 0),
    ('Cholécystite', 'Causes et lésions', 'Vésicule scléro-atrophique', 'Cholécystite chronique : vésicule petite, rétractée, à paroi épaissie.', 0),
    ('Cholécystite', 'Causes et lésions', 'Vésicule porcelaine', 'Calcification diffuse de la paroi vésiculaire, visible à la radiographie.', 0),
    ('Cholécystite', 'Signes fonctionnels et généraux', 'Colique hépatique', 'Douleur biliaire de l''épigastre ou de l''hypochondre droit. Au-delà de 6 heures, penser à la cholécystite.', 0),
    ('Cholécystite', 'Signes fonctionnels et généraux', 'Irradiation postérieure', 'Trajet de la douleur biliaire, vers l''arrière.', 0),
    ('Cholécystite', 'Signes fonctionnels et généraux', 'Fièvre avec frissons', 'Plus de 38,5 °C dans la cholécystite. Fait prélever des hémocultures.', 0),
    ('Cholécystite', 'Signes fonctionnels et généraux', 'Ictère', 'Absent dans la cholécystite typique. Sa présence fait chercher un calcul de la voie biliaire, un Mirizzi ou une angiocholite.', 0),
    ('Cholécystite', 'Examen physique', 'Signe de Murphy', 'La palpation de l''hypochondre droit bloque l''inspiration.', 0),
    ('Cholécystite', 'Examen physique', 'Défense de l''hypochondre droit', 'Réaction localisée de la paroi sous les côtes droites.', 0),
    ('Cholécystite', 'Examen physique', 'Grosse vésicule palpable', 'Vésicule distendue, perçue sous le rebord costal.', 0),
    ('Cholécystite', 'Examens', 'Échographie abdominale', 'Examen clé, en première intention. Fait le diagnostic de cholécystite dans 90 % des cas.', 0),
    ('Cholécystite', 'Examens', 'Paroi vésiculaire épaissie', 'Signe échographique : paroi de plus de 4 mm.', 0),
    ('Cholécystite', 'Examens', 'Murphy échographique', 'Douleur au passage de la sonde sur la vésicule.', 0),
    ('Cholécystite', 'Examens', 'Épanchement périvésiculaire', 'Liquide autour de la vésicule à l''échographie.', 0),
    ('Cholécystite', 'Examens', 'Bilan hépatique normal', 'Normal tant qu''il n''y a pas de calcul dans la voie biliaire principale.', 0),
    ('Cholécystite', 'Examens', 'Hémocultures', 'Systématiques devant une fièvre avec frissons.', 0),
    ('Cholécystite', 'Examens', 'Pneumocholécyste', 'Gaz dans la paroi de la vésicule. Signe la cholécystite emphysémateuse.', 0),
    ('Cholécystite', 'Formes et complications', 'Abcès périvésiculaire', 'Collection autour de la vésicule : les signes cliniques s''accentuent. Péritonite localisée.', 0),
    ('Cholécystite', 'Formes et complications', 'Fistule cholécysto-duodénale', 'La vésicule s''ouvre dans le duodénum. Un calcul peut y passer et donner un iléus biliaire.', 0),
    ('Cholécystite', 'Formes et complications', 'Iléus biliaire', 'Occlusion intestinale par un calcul passé dans l''intestin à travers une fistule.', 0),
    ('Cholécystite', 'Formes et complications', 'Syndrome de Mirizzi', 'Un calcul du collet ou du cystique comprime la voie biliaire principale : cholécystite avec ictère.', 0),
    ('Cholécystite', 'Formes et complications', 'Angiocholite', 'Infection de la voie biliaire principale. Diagnostic différentiel, et évolution possible du Mirizzi.', 0),
    ('Cholécystite', 'Formes et complications', 'Cholécystite emphysémateuse', 'Forme rare et grave, avec du gaz dans la paroi vésiculaire.', 0),
    ('Cholécystite', 'Formes et complications', 'Calculo-cancer', 'Cancer de la vésicule sur lithiase ancienne. Évolution des formes chroniques.', 0),
    ('Cholécystite', 'Traitement et suites', 'Cholécystectomie', 'Traitement de la cholécystite, encadré par des antibiotiques. La voie cœlioscopique est la référence.', 0),
    ('Cholécystite', 'Traitement et suites', 'Drainage percutané de la vésicule', 'Ponction ou drainage à travers la peau. Traitement instrumental, sans cholécystectomie.', 0),
    ('Cholécystite', 'Traitement et suites', 'Sphinctérotomie endoscopique', 'Geste endoscopique quand un calcul de la voie biliaire principale est associé.', 0),
    ('Cholécystite', 'Traitement et suites', 'Fistule biliaire externe', 'Fuite de bile après cholécystectomie : lâchage du cystique, canal aberrant ou plaie de la voie biliaire.', 0)
ON DUPLICATE KEY UPDATE chapitre = VALUES(chapitre), categorie = VALUES(categorie),
    fiche = VALUES(fiche), hors_cours = VALUES(hors_cours);

-- ----- Feuille « Mots » : 343 voisins (colonnes Voisin 1 à 4) -----
DROP TEMPORARY TABLE IF EXISTS tmp_voisin;
CREATE TEMPORARY TABLE tmp_voisin (mot VARCHAR(150), voisin VARCHAR(150), rang TINYINT);
INSERT INTO tmp_voisin VALUES
    ('Obstruction appendiculaire', 'Stercolithe', 1),
    ('Obstruction appendiculaire', 'Calcul enclavé dans le canal cystique', 2),
    ('Obstruction appendiculaire', 'Perforation d''organe creux', 3),
    ('Stercolithe', 'Obstruction appendiculaire', 1),
    ('Stercolithe', 'Calcul enclavé dans le canal cystique', 2),
    ('Stercolithe', 'Sludge', 3),
    ('Appendicite catarrhale', 'Appendicite suppurée', 1),
    ('Appendicite catarrhale', 'Appendicite gangreneuse', 2),
    ('Appendicite catarrhale', 'Hydrocholécyste', 3),
    ('Appendicite suppurée', 'Appendicite catarrhale', 1),
    ('Appendicite suppurée', 'Appendicite gangreneuse', 2),
    ('Appendicite suppurée', 'Pyocholécyste', 3),
    ('Appendicite gangreneuse', 'Appendicite suppurée', 1),
    ('Appendicite gangreneuse', 'Cholécystite gangréneuse', 2),
    ('Appendicite gangreneuse', 'Péritonite appendiculaire', 3),
    ('Tumeur carcinoïde', 'Calculo-cancer', 1),
    ('Tumeur carcinoïde', 'Maladie de Crohn', 2),
    ('Tumeur carcinoïde', 'Stercolithe', 3),
    ('Douleur de la fosse iliaque droite', 'Colique hépatique', 1),
    ('Douleur de la fosse iliaque droite', 'Douleur en coup de poignard', 2),
    ('Douleur de la fosse iliaque droite', 'Irradiation postérieure', 3),
    ('Fébricule', 'Fièvre avec frissons', 1),
    ('Fébricule', 'Langue saburrale', 2),
    ('Fébricule', 'Faciès crispé et terreux', 3),
    ('Langue saburrale', 'Fébricule', 1),
    ('Langue saburrale', 'Faciès crispé et terreux', 2),
    ('Langue saburrale', 'Marbrures', 3),
    ('Point de McBurney', 'Signe de Murphy', 1),
    ('Point de McBurney', 'Signe de Blumberg', 2),
    ('Point de McBurney', 'Signe de Rovsing', 3),
    ('Point de McBurney', 'Défense de la fosse iliaque droite', 4),
    ('Signe de Blumberg', 'Signe de Rovsing', 1),
    ('Signe de Blumberg', 'Point de McBurney', 2),
    ('Signe de Blumberg', 'Cri du Douglas', 3),
    ('Signe de Blumberg', 'Signe de Murphy', 4),
    ('Signe de Rovsing', 'Signe de Blumberg', 1),
    ('Signe de Rovsing', 'Point de McBurney', 2),
    ('Signe de Rovsing', 'Psoïtis', 3),
    ('Défense de la fosse iliaque droite', 'Contracture abdominale', 1),
    ('Défense de la fosse iliaque droite', 'Défense de l''hypochondre droit', 2),
    ('Défense de la fosse iliaque droite', 'Plastron appendiculaire', 3),
    ('Psoïtis', 'Signe de l''obturateur', 1),
    ('Psoïtis', 'Signe de Rovsing', 2),
    ('Psoïtis', 'Appendicite rétro-cæcale', 3),
    ('Signe de l''obturateur', 'Psoïtis', 1),
    ('Signe de l''obturateur', 'Douleur latéro-rectale droite', 2),
    ('Signe de l''obturateur', 'Appendicite pelvienne', 3),
    ('Douleur latéro-rectale droite', 'Cri du Douglas', 1),
    ('Douleur latéro-rectale droite', 'Douleur à la mobilisation du col utérin', 2),
    ('Douleur latéro-rectale droite', 'Signe de l''obturateur', 3),
    ('Plastron appendiculaire', 'Abcès appendiculaire', 1),
    ('Plastron appendiculaire', 'Abcès périvésiculaire', 2),
    ('Plastron appendiculaire', 'Défense de la fosse iliaque droite', 3),
    ('Abcès appendiculaire', 'Plastron appendiculaire', 1),
    ('Abcès appendiculaire', 'Abcès périvésiculaire', 2),
    ('Abcès appendiculaire', 'Péritonite appendiculaire', 3),
    ('Appendicite rétro-cæcale', 'Appendicite pelvienne', 1),
    ('Appendicite rétro-cæcale', 'Appendicite sous-hépatique', 2),
    ('Appendicite rétro-cæcale', 'Colique néphrétique', 3),
    ('Appendicite pelvienne', 'Appendicite rétro-cæcale', 1),
    ('Appendicite pelvienne', 'Appendicite méso-cæliaque', 2),
    ('Appendicite pelvienne', 'Salpingite', 3),
    ('Appendicite sous-hépatique', 'Appendicite rétro-cæcale', 1),
    ('Appendicite sous-hépatique', 'Appendicite pelvienne', 2),
    ('Appendicite sous-hépatique', 'Signe de Murphy', 3),
    ('Appendicite méso-cæliaque', 'Appendicite pelvienne', 1),
    ('Appendicite méso-cæliaque', 'Forme asthénique', 2),
    ('Appendicite méso-cæliaque', 'Iléus réflexe', 3),
    ('Appendicite du vieillard', 'Appendicite de la femme enceinte', 1),
    ('Appendicite du vieillard', 'Forme asthénique', 2),
    ('Appendicite du vieillard', 'Appendicite méso-cæliaque', 3),
    ('Appendicite de la femme enceinte', 'Appendicite du vieillard', 1),
    ('Appendicite de la femme enceinte', 'Appendicite rétro-cæcale', 2),
    ('Appendicite de la femme enceinte', 'Grossesse extra-utérine', 3),
    ('Hyperleucocytose à polynucléaires neutrophiles', 'Lipasémie', 1),
    ('Hyperleucocytose à polynucléaires neutrophiles', 'Hémocultures', 2),
    ('Hyperleucocytose à polynucléaires neutrophiles', 'Bilan hépatique normal', 3),
    ('Appendice incompressible', 'Paroi vésiculaire épaissie', 1),
    ('Appendice incompressible', 'Murphy échographique', 2),
    ('Appendice incompressible', 'Épanchement péritonéal', 3),
    ('Salpingite', 'Grossesse extra-utérine', 1),
    ('Salpingite', 'Péritonite d''origine génitale', 2),
    ('Salpingite', 'Appendicite pelvienne', 3),
    ('Grossesse extra-utérine', 'Salpingite', 1),
    ('Grossesse extra-utérine', 'Appendicite de la femme enceinte', 2),
    ('Grossesse extra-utérine', 'Colique néphrétique', 3),
    ('Colique néphrétique', 'Colique hépatique', 1),
    ('Colique néphrétique', 'Appendicite rétro-cæcale', 2),
    ('Colique néphrétique', 'Grossesse extra-utérine', 3),
    ('Adénolymphite mésentérique', 'Diverticule de Meckel', 1),
    ('Adénolymphite mésentérique', 'Maladie de Crohn', 2),
    ('Adénolymphite mésentérique', 'Salpingite', 3),
    ('Diverticule de Meckel', 'Adénolymphite mésentérique', 1),
    ('Diverticule de Meckel', 'Maladie de Crohn', 2),
    ('Diverticule de Meckel', 'Tumeur carcinoïde', 3),
    ('Maladie de Crohn', 'Adénolymphite mésentérique', 1),
    ('Maladie de Crohn', 'Diverticule de Meckel', 2),
    ('Maladie de Crohn', 'Tumeur carcinoïde', 3),
    ('Appendicectomie', 'Cholécystectomie', 1),
    ('Appendicectomie', 'Drainage percutané', 2),
    ('Appendicectomie', 'Toilette péritonéale', 3),
    ('Incision de McBurney', 'Incision de Jalaguier', 1),
    ('Incision de McBurney', 'Laparotomie médiane', 2),
    ('Incision de McBurney', 'Point de McBurney', 3),
    ('Incision de Jalaguier', 'Incision de McBurney', 1),
    ('Incision de Jalaguier', 'Laparotomie médiane', 2),
    ('Incision de Jalaguier', 'Drainage percutané', 3),
    ('Laparotomie médiane', 'Incision de McBurney', 1),
    ('Laparotomie médiane', 'Incision de Jalaguier', 2),
    ('Laparotomie médiane', 'Toilette péritonéale', 3),
    ('Drainage percutané', 'Drainage percutané de la vésicule', 1),
    ('Drainage percutané', 'Appendicectomie', 2),
    ('Drainage percutané', 'Incision de Jalaguier', 3),
    ('Syndrome du cinquième jour', 'Péritonite postopératoire', 1),
    ('Syndrome du cinquième jour', 'Fistule stercorale', 2),
    ('Syndrome du cinquième jour', 'Occlusion sur bride', 3),
    ('Fistule stercorale', 'Fistule biliaire externe', 1),
    ('Fistule stercorale', 'Syndrome du cinquième jour', 2),
    ('Fistule stercorale', 'Péritonite postopératoire', 3),
    ('Occlusion sur bride', 'Iléus biliaire', 1),
    ('Occlusion sur bride', 'Syndrome du cinquième jour', 2),
    ('Occlusion sur bride', 'Iléus réflexe', 3),
    ('Perforation d''organe creux', 'Perforation d''ulcère gastroduodénal', 1),
    ('Perforation d''organe creux', 'Péritonite primitive', 2),
    ('Perforation d''organe creux', 'Obstruction appendiculaire', 3),
    ('Péritonite primitive', 'Péritonite postopératoire', 1),
    ('Péritonite primitive', 'Perforation d''organe creux', 2),
    ('Péritonite primitive', 'Péritonite chimique', 3),
    ('Péritonite chimique', 'Péritonite primitive', 1),
    ('Péritonite chimique', 'Péritonite biliaire', 2),
    ('Péritonite chimique', 'Perforation d''ulcère gastroduodénal', 3),
    ('Iléus réflexe', 'Troisième secteur', 1),
    ('Iléus réflexe', 'Arrêt des matières et des gaz', 2),
    ('Iléus réflexe', 'Niveaux hydro-aériques', 3),
    ('Troisième secteur', 'Iléus réflexe', 1),
    ('Troisième secteur', 'Choc septique', 2),
    ('Troisième secteur', 'Aspiration gastrique', 3),
    ('Perforation d''ulcère gastroduodénal', 'Péritonite appendiculaire', 1),
    ('Perforation d''ulcère gastroduodénal', 'Péritonite biliaire', 2),
    ('Perforation d''ulcère gastroduodénal', 'Péritonite d''origine colique', 3),
    ('Péritonite appendiculaire', 'Perforation d''ulcère gastroduodénal', 1),
    ('Péritonite appendiculaire', 'Péritonite biliaire', 2),
    ('Péritonite appendiculaire', 'Plastron appendiculaire', 3),
    ('Péritonite d''origine colique', 'Perforation diastatique du cæcum', 1),
    ('Péritonite d''origine colique', 'Péritonite appendiculaire', 2),
    ('Péritonite d''origine colique', 'Péritonite d''origine génitale', 3),
    ('Péritonite biliaire', 'Péritonite appendiculaire', 1),
    ('Péritonite biliaire', 'Perforation d''ulcère gastroduodénal', 2),
    ('Péritonite biliaire', 'Pyocholécyste', 3),
    ('Péritonite d''origine génitale', 'Salpingite', 1),
    ('Péritonite d''origine génitale', 'Péritonite d''origine colique', 2),
    ('Péritonite d''origine génitale', 'Appendicite pelvienne', 3),
    ('Perforation diastatique du cæcum', 'Péritonite d''origine colique', 1),
    ('Perforation diastatique du cæcum', 'Perforation d''organe creux', 2),
    ('Perforation diastatique du cæcum', 'Intervention de Hartmann', 3),
    ('Péritonite postopératoire', 'Péritonite primitive', 1),
    ('Péritonite postopératoire', 'Syndrome du cinquième jour', 2),
    ('Péritonite postopératoire', 'Fistule stercorale', 3),
    ('Douleur en coup de poignard', 'Colique hépatique', 1),
    ('Douleur en coup de poignard', 'Douleur de la fosse iliaque droite', 2),
    ('Douleur en coup de poignard', 'Irradiation scapulaire', 3),
    ('Irradiation scapulaire', 'Irradiation postérieure', 1),
    ('Irradiation scapulaire', 'Hoquet', 2),
    ('Irradiation scapulaire', 'Douleur en coup de poignard', 3),
    ('Hoquet', 'Irradiation scapulaire', 1),
    ('Hoquet', 'Arrêt des matières et des gaz', 2),
    ('Hoquet', 'Iléus réflexe', 3),
    ('Arrêt des matières et des gaz', 'Iléus réflexe', 1),
    ('Arrêt des matières et des gaz', 'Niveaux hydro-aériques', 2),
    ('Arrêt des matières et des gaz', 'Hoquet', 3),
    ('Faciès crispé et terreux', 'Marbrures', 1),
    ('Faciès crispé et terreux', 'Langue saburrale', 2),
    ('Faciès crispé et terreux', 'Choc septique', 3),
    ('Marbrures', 'Faciès crispé et terreux', 1),
    ('Marbrures', 'Choc septique', 2),
    ('Marbrures', 'Forme toxique', 3),
    ('Ventre immobile', 'Contracture abdominale', 1),
    ('Ventre immobile', 'Cri du Douglas', 2),
    ('Ventre immobile', 'Défense de la fosse iliaque droite', 3),
    ('Contracture abdominale', 'Défense de la fosse iliaque droite', 1),
    ('Contracture abdominale', 'Défense de l''hypochondre droit', 2),
    ('Contracture abdominale', 'Ventre immobile', 3),
    ('Contracture abdominale', 'Cri du Douglas', 4),
    ('Cri du Douglas', 'Contracture abdominale', 1),
    ('Cri du Douglas', 'Douleur latéro-rectale droite', 2),
    ('Cri du Douglas', 'Douleur à la mobilisation du col utérin', 3),
    ('Douleur à la mobilisation du col utérin', 'Cri du Douglas', 1),
    ('Douleur à la mobilisation du col utérin', 'Douleur latéro-rectale droite', 2),
    ('Douleur à la mobilisation du col utérin', 'Péritonite d''origine génitale', 3),
    ('Forme asthénique', 'Forme toxique', 1),
    ('Forme asthénique', 'Appendicite du vieillard', 2),
    ('Forme asthénique', 'Appendicite méso-cæliaque', 3),
    ('Forme toxique', 'Forme asthénique', 1),
    ('Forme toxique', 'Choc septique', 2),
    ('Forme toxique', 'Cholécystite gangréneuse', 3),
    ('Choc septique', 'Forme toxique', 1),
    ('Choc septique', 'Pyléphlébite', 2),
    ('Choc septique', 'Troisième secteur', 3),
    ('Pyléphlébite', 'Choc septique', 1),
    ('Pyléphlébite', 'Infarctus entéro-mésentérique', 2),
    ('Pyléphlébite', 'Forme toxique', 3),
    ('Pneumopéritoine', 'Niveaux hydro-aériques', 1),
    ('Pneumopéritoine', 'Grisaille diffuse', 2),
    ('Pneumopéritoine', 'Épanchement péritonéal', 3),
    ('Pneumopéritoine', 'Pneumocholécyste', 4),
    ('Niveaux hydro-aériques', 'Pneumopéritoine', 1),
    ('Niveaux hydro-aériques', 'Grisaille diffuse', 2),
    ('Niveaux hydro-aériques', 'Iléus réflexe', 3),
    ('Grisaille diffuse', 'Pneumopéritoine', 1),
    ('Grisaille diffuse', 'Niveaux hydro-aériques', 2),
    ('Grisaille diffuse', 'Épanchement péritonéal', 3),
    ('Épanchement péritonéal', 'Épanchement périvésiculaire', 1),
    ('Épanchement péritonéal', 'Grisaille diffuse', 2),
    ('Épanchement péritonéal', 'Pneumopéritoine', 3),
    ('Radiographie du thorax debout', 'Échographie abdominale', 1),
    ('Radiographie du thorax debout', 'Pneumopéritoine', 2),
    ('Radiographie du thorax debout', 'Lipasémie', 3),
    ('Lipasémie', 'Pancréatite aiguë', 1),
    ('Lipasémie', 'Hyperleucocytose à polynucléaires neutrophiles', 2),
    ('Lipasémie', 'Bilan hépatique normal', 3),
    ('Infarctus entéro-mésentérique', 'Infarctus du myocarde', 1),
    ('Infarctus entéro-mésentérique', 'Pancréatite aiguë', 2),
    ('Infarctus entéro-mésentérique', 'Pyléphlébite', 3),
    ('Infarctus du myocarde', 'Infarctus entéro-mésentérique', 1),
    ('Infarctus du myocarde', 'Pancréatite aiguë', 2),
    ('Infarctus du myocarde', 'Douleur en coup de poignard', 3),
    ('Pancréatite aiguë', 'Lipasémie', 1),
    ('Pancréatite aiguë', 'Infarctus du myocarde', 2),
    ('Pancréatite aiguë', 'Perforation d''ulcère gastroduodénal', 3),
    ('Aspiration gastrique', 'Troisième secteur', 1),
    ('Aspiration gastrique', 'Toilette péritonéale', 2),
    ('Aspiration gastrique', 'Drainage percutané', 3),
    ('Toilette péritonéale', 'Aspiration gastrique', 1),
    ('Toilette péritonéale', 'Laparotomie médiane', 2),
    ('Toilette péritonéale', 'Appendicectomie', 3),
    ('Suture de l''ulcère', 'Intervention de Hartmann', 1),
    ('Suture de l''ulcère', 'Double stomie', 2),
    ('Suture de l''ulcère', 'Appendicectomie', 3),
    ('Intervention de Hartmann', 'Double stomie', 1),
    ('Intervention de Hartmann', 'Suture de l''ulcère', 2),
    ('Intervention de Hartmann', 'Perforation diastatique du cæcum', 3),
    ('Double stomie', 'Intervention de Hartmann', 1),
    ('Double stomie', 'Suture de l''ulcère', 2),
    ('Double stomie', 'Fistule stercorale', 3),
    ('Calcul enclavé dans le canal cystique', 'Stercolithe', 1),
    ('Calcul enclavé dans le canal cystique', 'Sludge', 2),
    ('Calcul enclavé dans le canal cystique', 'Obstruction appendiculaire', 3),
    ('Sludge', 'Calcul enclavé dans le canal cystique', 1),
    ('Sludge', 'Stercolithe', 2),
    ('Sludge', 'Cholécystite alithiasique', 3),
    ('Hydrocholécyste', 'Pyocholécyste', 1),
    ('Hydrocholécyste', 'Cholécystite gangréneuse', 2),
    ('Hydrocholécyste', 'Appendicite catarrhale', 3),
    ('Pyocholécyste', 'Hydrocholécyste', 1),
    ('Pyocholécyste', 'Appendicite suppurée', 2),
    ('Pyocholécyste', 'Péritonite biliaire', 3),
    ('Cholécystite gangréneuse', 'Cholécystite emphysémateuse', 1),
    ('Cholécystite gangréneuse', 'Appendicite gangreneuse', 2),
    ('Cholécystite gangréneuse', 'Pyocholécyste', 3),
    ('Cholécystite alithiasique', 'Sludge', 1),
    ('Cholécystite alithiasique', 'Cholécystite emphysémateuse', 2),
    ('Cholécystite alithiasique', 'Cholécystite gangréneuse', 3),
    ('Vésicule scléro-atrophique', 'Vésicule porcelaine', 1),
    ('Vésicule scléro-atrophique', 'Calculo-cancer', 2),
    ('Vésicule scléro-atrophique', 'Grosse vésicule palpable', 3),
    ('Vésicule porcelaine', 'Vésicule scléro-atrophique', 1),
    ('Vésicule porcelaine', 'Calculo-cancer', 2),
    ('Vésicule porcelaine', 'Pneumocholécyste', 3),
    ('Colique hépatique', 'Douleur de la fosse iliaque droite', 1),
    ('Colique hépatique', 'Douleur en coup de poignard', 2),
    ('Colique hépatique', 'Colique néphrétique', 3),
    ('Irradiation postérieure', 'Irradiation scapulaire', 1),
    ('Irradiation postérieure', 'Colique hépatique', 2),
    ('Irradiation postérieure', 'Douleur de la fosse iliaque droite', 3),
    ('Fièvre avec frissons', 'Fébricule', 1),
    ('Fièvre avec frissons', 'Hémocultures', 2),
    ('Fièvre avec frissons', 'Ictère', 3),
    ('Ictère', 'Syndrome de Mirizzi', 1),
    ('Ictère', 'Angiocholite', 2),
    ('Ictère', 'Fièvre avec frissons', 3),
    ('Signe de Murphy', 'Point de McBurney', 1),
    ('Signe de Murphy', 'Signe de Blumberg', 2),
    ('Signe de Murphy', 'Murphy échographique', 3),
    ('Défense de l''hypochondre droit', 'Défense de la fosse iliaque droite', 1),
    ('Défense de l''hypochondre droit', 'Contracture abdominale', 2),
    ('Défense de l''hypochondre droit', 'Signe de Murphy', 3),
    ('Grosse vésicule palpable', 'Plastron appendiculaire', 1),
    ('Grosse vésicule palpable', 'Vésicule scléro-atrophique', 2),
    ('Grosse vésicule palpable', 'Défense de l''hypochondre droit', 3),
    ('Échographie abdominale', 'Radiographie du thorax debout', 1),
    ('Échographie abdominale', 'Murphy échographique', 2),
    ('Échographie abdominale', 'Paroi vésiculaire épaissie', 3),
    ('Paroi vésiculaire épaissie', 'Appendice incompressible', 1),
    ('Paroi vésiculaire épaissie', 'Épanchement périvésiculaire', 2),
    ('Paroi vésiculaire épaissie', 'Murphy échographique', 3),
    ('Murphy échographique', 'Signe de Murphy', 1),
    ('Murphy échographique', 'Paroi vésiculaire épaissie', 2),
    ('Murphy échographique', 'Appendice incompressible', 3),
    ('Épanchement périvésiculaire', 'Épanchement péritonéal', 1),
    ('Épanchement périvésiculaire', 'Paroi vésiculaire épaissie', 2),
    ('Épanchement périvésiculaire', 'Abcès périvésiculaire', 3),
    ('Bilan hépatique normal', 'Lipasémie', 1),
    ('Bilan hépatique normal', 'Hyperleucocytose à polynucléaires neutrophiles', 2),
    ('Bilan hépatique normal', 'Ictère', 3),
    ('Hémocultures', 'Fièvre avec frissons', 1),
    ('Hémocultures', 'Hyperleucocytose à polynucléaires neutrophiles', 2),
    ('Hémocultures', 'Lipasémie', 3),
    ('Pneumocholécyste', 'Pneumopéritoine', 1),
    ('Pneumocholécyste', 'Cholécystite emphysémateuse', 2),
    ('Pneumocholécyste', 'Vésicule porcelaine', 3),
    ('Abcès périvésiculaire', 'Abcès appendiculaire', 1),
    ('Abcès périvésiculaire', 'Plastron appendiculaire', 2),
    ('Abcès périvésiculaire', 'Épanchement périvésiculaire', 3),
    ('Fistule cholécysto-duodénale', 'Iléus biliaire', 1),
    ('Fistule cholécysto-duodénale', 'Fistule stercorale', 2),
    ('Fistule cholécysto-duodénale', 'Syndrome de Mirizzi', 3),
    ('Iléus biliaire', 'Fistule cholécysto-duodénale', 1),
    ('Iléus biliaire', 'Occlusion sur bride', 2),
    ('Iléus biliaire', 'Iléus réflexe', 3),
    ('Syndrome de Mirizzi', 'Angiocholite', 1),
    ('Syndrome de Mirizzi', 'Ictère', 2),
    ('Syndrome de Mirizzi', 'Fistule cholécysto-duodénale', 3),
    ('Angiocholite', 'Syndrome de Mirizzi', 1),
    ('Angiocholite', 'Ictère', 2),
    ('Angiocholite', 'Pyocholécyste', 3),
    ('Cholécystite emphysémateuse', 'Cholécystite gangréneuse', 1),
    ('Cholécystite emphysémateuse', 'Pneumocholécyste', 2),
    ('Cholécystite emphysémateuse', 'Cholécystite alithiasique', 3),
    ('Calculo-cancer', 'Vésicule porcelaine', 1),
    ('Calculo-cancer', 'Vésicule scléro-atrophique', 2),
    ('Calculo-cancer', 'Tumeur carcinoïde', 3),
    ('Cholécystectomie', 'Appendicectomie', 1),
    ('Cholécystectomie', 'Drainage percutané de la vésicule', 2),
    ('Cholécystectomie', 'Sphinctérotomie endoscopique', 3),
    ('Drainage percutané de la vésicule', 'Drainage percutané', 1),
    ('Drainage percutané de la vésicule', 'Cholécystectomie', 2),
    ('Drainage percutané de la vésicule', 'Sphinctérotomie endoscopique', 3),
    ('Sphinctérotomie endoscopique', 'Cholécystectomie', 1),
    ('Sphinctérotomie endoscopique', 'Drainage percutané de la vésicule', 2),
    ('Sphinctérotomie endoscopique', 'Angiocholite', 3),
    ('Fistule biliaire externe', 'Fistule stercorale', 1),
    ('Fistule biliaire externe', 'Péritonite postopératoire', 2),
    ('Fistule biliaire externe', 'Fistule cholécysto-duodénale', 3);
INSERT INTO mot_voisin (mot_id, voisin_id, rang)
    SELECT a.id, b.id, t.rang FROM tmp_voisin t JOIN mot a ON a.mot = t.mot JOIN mot b ON b.mot = t.voisin
ON DUPLICATE KEY UPDATE rang = VALUES(rang);

-- ----- Feuille « Paires de départ » : 12 paires -----
DROP TEMPORARY TABLE IF EXISTS tmp_paire;
CREATE TEMPORARY TABLE tmp_paire (mot_a VARCHAR(150), mot_b VARCHAR(150), rapprochement TEXT, distinction TEXT);
INSERT INTO tmp_paire VALUES
    ('Point de McBurney', 'Signe de Murphy', 'Douleur provoquée à la palpation, à droite', 'Fosse iliaque droite / hypochondre droit, inspiration bloquée'),
    ('Signe de Blumberg', 'Signe de Rovsing', 'Signes de l''appendicite, douleur ressentie en fosse iliaque droite', 'Décompression à droite / pression à gauche'),
    ('Défense de la fosse iliaque droite', 'Contracture abdominale', 'Réaction de la paroi à la palpation', 'Localisée / généralisée, ventre de bois'),
    ('Cri du Douglas', 'Douleur latéro-rectale droite', 'Douleur au toucher rectal', 'Tout le cul-de-sac, péritonite / un seul côté, appendicite'),
    ('Pneumopéritoine', 'Niveaux hydro-aériques', 'Images gazeuses à la radiographie', 'Air libre, perforation / air dans l''intestin, iléus'),
    ('Appendice incompressible', 'Paroi vésiculaire épaissie', 'Signes échographiques chiffrés', '6 mm ou plus / plus de 4 mm'),
    ('Plastron appendiculaire', 'Abcès appendiculaire', 'Péritonite localisée de la fosse iliaque droite', 'Masse inflammatoire, antibiotiques / collection, drainage'),
    ('Appendicite rétro-cæcale', 'Appendicite pelvienne', 'Formes topographiques', 'Psoïtis, douleur lombaire / douleur au toucher rectal'),
    ('Hydrocholécyste', 'Pyocholécyste', 'Stades de la cholécystite aiguë', 'Bile stérile / bile infectée'),
    ('Forme asthénique', 'Forme toxique', 'Formes trompeuses de péritonite, peu de signes locaux', 'Occlusion fébrile du sujet fragile / signes généraux au premier plan'),
    ('Perforation d''ulcère gastroduodénal', 'Péritonite appendiculaire', 'Causes fréquentes de péritonite', 'Coup de poignard, pneumopéritoine / fosse iliaque droite, sujet jeune, pas de pneumopéritoine'),
    ('Syndrome de Mirizzi', 'Angiocholite', 'Cholécystite avec ictère', 'Voie biliaire comprimée par un calcul / voie biliaire infectée');
INSERT INTO paire_depart (mot_a_id, mot_b_id, rapprochement, distinction)
    SELECT a.id, b.id, t.rapprochement, t.distinction FROM tmp_paire t JOIN mot a ON a.mot = t.mot_a JOIN mot b ON b.mot = t.mot_b
ON DUPLICATE KEY UPDATE rapprochement = VALUES(rapprochement), distinction = VALUES(distinction);

DROP TEMPORARY TABLE IF EXISTS tmp_carte, tmp_lien, tmp_voisin, tmp_paire;
-- <<<<< FIN CONTENU EXCEL <<<<<
