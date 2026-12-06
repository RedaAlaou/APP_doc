"""
Exporte le contenu du backoffice dans l'APK (données embarquées).

Prérequis : MySQL démarré + backoffice lancé (tools\\start-backoffice.bat).
Usage     : python tools\\export_donnees_app.py
Ensuite   : recompiler l'APK (gradlew assembleDebug).

Les fichiers sont écrits dans AppMobile/app/src/main/assets/seed/api/,
avec le nom attendu par DonneesEmbarqueesInterceptor :
  api/questions?specialiteId=3  ->  questions_specialiteId_3.json
"""
import json
import os
import sys
import urllib.request

BASE = "http://localhost:8081/docmystere-backoffice/api/"
ICI = os.path.dirname(os.path.abspath(__file__))
DEST = os.path.join(ICI, "..", "Code-20261113T125626Z-1-001", "Code", "AppMobile",
                    "app", "src", "main", "assets", "seed", "api")


def recuperer(endpoint, **params):
    url = BASE + endpoint
    if params:
        url += "?" + "&".join(f"{k}={v}" for k, v in params.items())
    with urllib.request.urlopen(url, timeout=10) as r:
        brut = r.read()
    donnees = json.loads(brut.decode("utf-8"))  # vérifie que c'est du JSON valide
    nom = endpoint + "".join(f"_{k}_{params[k]}" for k in sorted(params)) + ".json"
    with open(os.path.join(DEST, nom), "w", encoding="utf-8") as f:
        json.dump(donnees, f, ensure_ascii=False)
    return donnees


def main():
    try:
        urllib.request.urlopen(BASE + "branches", timeout=5).read()
    except Exception as e:
        sys.exit(f"Backoffice injoignable ({e}).\n"
                 "Démarre MySQL puis tools\\start-backoffice.bat, et relance ce script.")

    os.makedirs(DEST, exist_ok=True)
    for f in os.listdir(DEST):  # repartir d'une copie propre
        if f.endswith(".json"):
            os.remove(os.path.join(DEST, f))

    branches = recuperer("branches")
    specialites = recuperer("specialites")
    cartes = recuperer("cartes")
    differentiels = recuperer("differentiels")

    for b in branches:
        recuperer("specialites", brancheId=b["id"])

    nb_questions = 0
    for s in specialites:
        sid = s["id"]
        recuperer("cartes", specialiteId=sid)
        recuperer("differentiels", specialiteId=sid)
        recuperer("bareme", specialiteId=sid)
        nb_questions += len(recuperer("questions", specialiteId=sid))

    print(f"OK -> {os.path.normpath(DEST)}")
    print(f"  {len(branches)} branches, {len(specialites)} spécialités, {len(cartes)} cartes,")
    print(f"  {len(differentiels)} différentiels, {nb_questions} questions QCM")
    print("Recompile maintenant l'APK pour les inclure.")


if __name__ == "__main__":
    main()
