"""
Import de la banque de contenu Excel (Doc_Mystere_Banque_de_contenu_v1.xlsx).

Le script lit TOUTES les feuilles et génère un bloc SQL ADDITIF (aucune
suppression, relançable sans créer de doublons) :

  Lisez-moi        -> recopié en commentaire en tête du bloc
  Appendicite,     -> branche "Chirurgie" + une spécialité par feuille
  Péritonite,         + une carte (carte_medicale) par diagnostic
  Cholécystite        + liens carte_differentiel (Mots voisins qui sont des diagnostics)
  Mots             -> tables mot + mot_voisin
  Paires de départ -> table paire_depart

Colonnes des feuilles de chapitre -> carte_medicale :
  Diagnostic -> nom            Type -> categorie         Fiche -> definition
  Signes cliniques -> signes_cliniques                   Causes et lésions -> contexte
  Examens paracliniques -> examens_paracliniques (+ affiché dans resume)
  Traitement et suites  -> traitement            (+ affiché dans resume)
  Mots voisins          -> mots_voisins (texte complet) + carte_differentiel

Le même bloc est :
  1. écrit dans tools/import_excel.sql (pour mettre à jour une base existante) ;
  2. inséré à la fin de schema.sql, entre les marqueurs DEBUT/FIN CONTENU EXCEL
     (remplacé à chaque exécution).

Usage :  python import_excel.py
"""
import openpyxl

XLSX = r"C:\app docteur\Doc_Mystere_Banque_de_contenu_v1.xlsx"
SCHEMA = r"C:\app docteur\schema.sql"
OUT = r"C:\app docteur\tools\import_excel.sql"

CHAPITRES = ["Appendicite", "Péritonite", "Cholécystite"]
BRANCHE = "Chirurgie"
DEBUT = "-- >>>>> DEBUT CONTENU EXCEL"
FIN = "-- <<<<< FIN CONTENU EXCEL"


def txt(v):
    if v is None:
        return None
    s = str(v).strip()
    return s or None


def q(v):
    if v is None:
        return "NULL"
    if isinstance(v, int):
        return str(v)
    return "'" + v.replace("\\", "\\\\").replace("'", "''") + "'"


def rows(ws):
    """Lignes d'une feuille sous forme de dict {en-tête: valeur}."""
    it = ws.iter_rows(values_only=True)
    head = [txt(h) for h in next(it)]
    for r in it:
        d = {h: txt(v) for h, v in zip(head, r) if h}
        if any(d.values()):
            yield d


def values(lignes, indent="    "):
    return ",\n".join(indent + "(" + ", ".join(q(v) for v in l) + ")" for l in lignes) + ";"


wb = openpyxl.load_workbook(XLSX, data_only=True)

# ---------- Lecture ----------
lisez_moi = [txt(r[0]) or "" for r in wb["Lisez-moi"].iter_rows(values_only=True)]

cartes = []
for chap in CHAPITRES:
    for d in rows(wb[chap]):
        if not d.get("Diagnostic"):
            continue
        ex, tr = d.get("Examens paracliniques"), d.get("Traitement et suites")
        resume = "\n".join(p for p in [ex and "Examens : " + ex, tr and "Traitement : " + tr] if p) or None
        cartes.append([chap, d["Diagnostic"], d.get("Type"), d.get("Causes et lésions"),
                       d.get("Fiche") or "", d.get("Signes cliniques") or "", resume,
                       ex, tr, d.get("Mots voisins")])

noms_diag = {c[1].lower(): c[1] for c in cartes}
liens = sorted({(c[1], noms_diag[v.strip().lower()])
                for c in cartes for v in (c[9] or "").split(";")
                if v.strip().lower() in noms_diag and v.strip().lower() != c[1].lower()})

mots, voisins = [], []
for d in rows(wb["Mots"]):
    if not d.get("Mot"):
        continue
    mots.append([d.get("Chapitre"), d.get("Catégorie"), d["Mot"], d.get("Fiche"),
                 1 if (d.get("Hors cours") or "").lower() == "oui" else 0])
    for rang in range(1, 5):
        v = d.get(f"Voisin {rang}")
        if v:
            voisins.append([d["Mot"], v, rang])

paires = [[d["Mot A"], d["Mot B"], d.get("Ce qui les rapproche"), d.get("Ce qui les distingue")]
          for d in rows(wb["Paires de départ"]) if d.get("Mot A") and d.get("Mot B")]

# ---------- Génération SQL ----------
L = []
w = L.append
w(DEBUT + " (généré par tools/import_excel.py — ne pas modifier à la main) >>>>>")
w("-- =============================================")
w("-- Banque de contenu Excel — feuille « Lisez-moi » :")
for l in lisez_moi:
    w(("--   " + l).rstrip())
w("-- =============================================")
w("-- Import ADDITIF : rien n'est supprimé, aucun doublon si on le relance.")
w("SET NAMES utf8mb4;")
w("")
w("SET @e = (SELECT id FROM personne WHERE role = 'admin' ORDER BY id LIMIT 1);")
w(f"INSERT INTO branche (nom, icone) SELECT {q(BRANCHE)}, 'ic_chirurgie' FROM DUAL")
w(f"    WHERE NOT EXISTS (SELECT 1 FROM branche WHERE nom = {q(BRANCHE)});")
w(f"SET @b = (SELECT id FROM branche WHERE nom = {q(BRANCHE)} ORDER BY id LIMIT 1);")
w("")
w("-- ----- Spécialités : une par feuille de chapitre -----")
for ch in CHAPITRES:
    w(f"INSERT INTO specialite (nom, icone, description, branche_id) SELECT {q(ch)}, NULL, {q('Chapitre ' + ch)}, @b FROM DUAL")
    w(f"    WHERE NOT EXISTS (SELECT 1 FROM specialite WHERE nom = {q(ch)} AND branche_id = @b);")
w("")
w(f"-- ----- Cartes : {len(cartes)} diagnostics des feuilles " + ", ".join(
    f"{ch} ({sum(c[0] == ch for c in cartes)})" for ch in CHAPITRES) + " -----")
w("DROP TEMPORARY TABLE IF EXISTS tmp_carte;")
w("CREATE TEMPORARY TABLE tmp_carte (theme VARCHAR(100), nom VARCHAR(150), categorie VARCHAR(100), contexte TEXT,")
w("    definition TEXT, signes_cliniques TEXT, resume TEXT, examens_paracliniques TEXT, traitement TEXT, mots_voisins TEXT);")
w("INSERT INTO tmp_carte VALUES")
w(values(cartes))
w("UPDATE carte_medicale c")
w("    JOIN specialite s ON s.id = c.specialite_id AND s.branche_id = @b")
w("    JOIN tmp_carte t ON t.theme = s.nom AND t.nom = c.nom")
w("    SET c.categorie = t.categorie, c.contexte = t.contexte, c.definition = t.definition,")
w("        c.signes_cliniques = t.signes_cliniques, c.resume = t.resume,")
w("        c.examens_paracliniques = t.examens_paracliniques, c.traitement = t.traitement, c.mots_voisins = t.mots_voisins;")
w("INSERT INTO carte_medicale (enseignant_id, specialite_id, nom, categorie, contexte, definition, signes_cliniques,")
w("                            resume, examens_paracliniques, traitement, mots_voisins)")
w("    SELECT @e, s.id, t.nom, t.categorie, t.contexte, t.definition, t.signes_cliniques,")
w("           t.resume, t.examens_paracliniques, t.traitement, t.mots_voisins")
w("    FROM tmp_carte t JOIN specialite s ON s.nom = t.theme AND s.branche_id = @b")
w("    WHERE NOT EXISTS (SELECT 1 FROM carte_medicale c WHERE c.nom = t.nom AND c.specialite_id = s.id);")
w("")
w(f"-- ----- Diagnostics différentiels : {len(liens)} liens (Mots voisins qui sont aussi des diagnostics) -----")
w("DROP TEMPORARY TABLE IF EXISTS tmp_lien;")
w("CREATE TEMPORARY TABLE tmp_lien (carte VARCHAR(150), differentiel VARCHAR(150));")
w("INSERT INTO tmp_lien VALUES")
w(values(liens))
w("INSERT IGNORE INTO carte_differentiel (carte_id, differentiel_id)")
w("    SELECT x.id, y.id FROM tmp_lien l")
w("    JOIN carte_medicale x ON x.nom = l.carte")
w("    JOIN carte_medicale y ON y.nom = l.differentiel")
w("    JOIN specialite sx ON sx.id = x.specialite_id AND sx.branche_id = @b")
w("    JOIN specialite sy ON sy.id = y.specialite_id AND sy.branche_id = @b")
w(f"    WHERE sx.nom IN ({', '.join(q(c) for c in CHAPITRES)}) AND sy.nom IN ({', '.join(q(c) for c in CHAPITRES)});")
w("")
w(f"-- ----- Feuille « Mots » : {len(mots)} mots -----")
w("INSERT INTO mot (chapitre, categorie, mot, fiche, hors_cours) VALUES")
w(values(mots)[:-1])
w("ON DUPLICATE KEY UPDATE chapitre = VALUES(chapitre), categorie = VALUES(categorie),")
w("    fiche = VALUES(fiche), hors_cours = VALUES(hors_cours);")
w("")
w(f"-- ----- Feuille « Mots » : {len(voisins)} voisins (colonnes Voisin 1 à 4) -----")
w("DROP TEMPORARY TABLE IF EXISTS tmp_voisin;")
w("CREATE TEMPORARY TABLE tmp_voisin (mot VARCHAR(150), voisin VARCHAR(150), rang TINYINT);")
w("INSERT INTO tmp_voisin VALUES")
w(values(voisins))
w("INSERT INTO mot_voisin (mot_id, voisin_id, rang)")
w("    SELECT a.id, b.id, t.rang FROM tmp_voisin t JOIN mot a ON a.mot = t.mot JOIN mot b ON b.mot = t.voisin")
w("ON DUPLICATE KEY UPDATE rang = VALUES(rang);")
w("")
w(f"-- ----- Feuille « Paires de départ » : {len(paires)} paires -----")
w("DROP TEMPORARY TABLE IF EXISTS tmp_paire;")
w("CREATE TEMPORARY TABLE tmp_paire (mot_a VARCHAR(150), mot_b VARCHAR(150), rapprochement TEXT, distinction TEXT);")
w("INSERT INTO tmp_paire VALUES")
w(values(paires))
w("INSERT INTO paire_depart (mot_a_id, mot_b_id, rapprochement, distinction)")
w("    SELECT a.id, b.id, t.rapprochement, t.distinction FROM tmp_paire t JOIN mot a ON a.mot = t.mot_a JOIN mot b ON b.mot = t.mot_b")
w("ON DUPLICATE KEY UPDATE rapprochement = VALUES(rapprochement), distinction = VALUES(distinction);")
w("")
w("DROP TEMPORARY TABLE IF EXISTS tmp_carte, tmp_lien, tmp_voisin, tmp_paire;")
w(FIN + " <<<<<")
bloc = "\n".join(L) + "\n"

# 1) fichier d'import pour une base existante
with open(OUT, "w", encoding="utf-8") as f:
    f.write("USE docmystere;\n" + bloc)

# 2) bloc inséré (ou remplacé) à la fin de schema.sql
with open(SCHEMA, encoding="utf-8", newline="") as f:
    raw = f.read()
eol = "\r\n" if "\r\n" in raw else "\n"
schema = raw.replace("\r\n", "\n")
if DEBUT in schema and FIN in schema:
    # remplace seulement l'ancien bloc, garde tout ce qui est avant et après
    avant = schema[:schema.index(DEBUT)]
    apres = schema[schema.index("\n", schema.index(FIN)) + 1:]
    schema = avant + bloc + apres
else:
    schema = schema.rstrip() + "\n\n" + bloc
with open(SCHEMA, "w", encoding="utf-8", newline="") as f:
    f.write(schema.replace("\n", eol))

print(f"cartes={len(cartes)} liens={len(liens)} mots={len(mots)} voisins={len(voisins)} paires={len(paires)}")
print("ecrit :", OUT, "et", SCHEMA)
