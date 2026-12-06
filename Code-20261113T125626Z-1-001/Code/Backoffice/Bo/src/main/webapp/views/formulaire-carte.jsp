<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — <c:choose><c:when test="${carte.id != 0}">Modifier</c:when><c:otherwise>Ajouter</c:otherwise></c:choose> une carte</title>
    <style>
        *{box-sizing:border-box;margin:0;padding:0}
        body{font-family:'Segoe UI',Arial,sans-serif;background:#0d0d1a;color:#fff;min-height:100vh}
        header{padding:20px 32px;display:flex;justify-content:space-between;align-items:center}
        .header-title{font-size:22px;font-weight:900;color:#F4A622}
        .btn-back{color:#7070a0;text-decoration:none;font-size:13px;padding:8px 18px;border:1px solid #2e2e5a;border-radius:50px;transition:all .2s;font-weight:600}
        .btn-back:hover{border-color:#F4A622;color:#F4A622}
        .container{max-width:780px;margin:0 auto;padding:0 24px 48px}
        .info-box{background:rgba(244,166,34,.08);border:1px solid rgba(244,166,34,.25);border-radius:14px;padding:14px 16px;display:flex;gap:10px;margin-bottom:20px;font-size:12px;color:#B0B0C0;line-height:1.5}
        .info-box strong{color:#F4A622}
        .form-card{background:#1e1e3a;border-radius:24px;border:1px solid #2e2e5a;overflow:hidden}
        .form-card-header{background:#252550;padding:18px 26px;border-bottom:1px solid #2e2e5a;display:flex;align-items:center;gap:12px}
        .form-icon{width:42px;height:42px;background:rgba(244,166,34,.15);border-radius:12px;display:flex;align-items:center;justify-content:center;font-size:20px}
        .form-card-title{font-size:17px;font-weight:800;color:#fff}
        .form-card-body{padding:24px}
        .form-row{display:grid;grid-template-columns:1fr 1fr;gap:16px}
        .form-row-3{display:grid;grid-template-columns:1fr 1fr 1fr;gap:16px}
        .form-group{margin-bottom:18px}
        label{display:block;color:#7070a0;font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:8px}
        .required{color:#F4A622}
        input[type=text],textarea,select{width:100%;padding:12px 14px;background:#0d0d1a;border:1.5px solid #2e2e5a;border-radius:12px;color:#fff;font-size:14px;font-family:'Segoe UI',Arial,sans-serif;outline:none;transition:border-color .25s}
        input:focus,textarea:focus,select:focus{border-color:#F4A622}
        input::placeholder,textarea::placeholder{color:#404060}
        textarea{height:80px;resize:vertical}
        select option{background:#1e1e3a}
        select option:disabled{color:#404060}
        .divider{display:flex;align-items:center;gap:10px;margin:4px 0 18px}
        .divider-label{font-size:11px;font-weight:700;color:#7070a0;text-transform:uppercase;letter-spacing:1px;white-space:nowrap}
        .divider-line{flex:1;height:1px;background:#2e2e5a}
        .form-footer{padding:18px 26px;border-top:1px solid #2e2e5a;display:flex;gap:10px}
        .btn-save{flex:1;padding:14px;background:#F4A622;color:#0d0d1a;border:none;border-radius:50px;font-size:15px;font-weight:800;cursor:pointer;transition:background .2s}
        .btn-save:hover{background:#d4891a}
        .btn-cancel{padding:14px 24px;background:transparent;color:#7070a0;border:1.5px solid #2e2e5a;border-radius:50px;text-decoration:none;font-size:15px;font-weight:700;transition:all .2s}
        .btn-cancel:hover{border-color:#7070a0;color:#fff}

        /* Badge branche sélectionnée */
        .branche-badge{display:inline-block;background:rgba(244,166,34,.12);color:#F4A622;border:1px solid rgba(244,166,34,.25);padding:3px 10px;border-radius:50px;font-size:11px;font-weight:700;margin-top:6px;display:none}
    </style>
</head>
<body>

<header>
    <div class="header-title">
        <c:choose>
            <c:when test="${carte.id != 0}">Modifier la carte</c:when>
            <c:otherwise>Nouvelle carte</c:otherwise>
        </c:choose>
    </div>
    <a href="cartes" class="btn-back">← Retour</a>
</header>

<div class="container">
    <div class="info-box">
        💡 <span><strong>Conseil :</strong> Les champs marqués <strong style="color:#F4A622">*</strong> sont obligatoires.
        Après avoir ajouté la carte, vous pourrez lui lier des <strong>différentiels</strong> et ajouter des <strong>questions QCM</strong>.</span>
    </div>

    <div class="form-card">
        <div class="form-card-header">
            <div class="form-icon">
                <c:choose><c:when test="${carte.id != 0}">✏️</c:when><c:otherwise>🩺</c:otherwise></c:choose>
            </div>
            <div class="form-card-title">
                <c:choose>
                    <c:when test="${carte.id != 0}">${carte.nom}</c:when>
                    <c:otherwise>Informations de la pathologie</c:otherwise>
                </c:choose>
            </div>
        </div>

        <form method="post" action="cartes">
            <c:if test="${carte.id != 0}">
                <input type="hidden" name="id" value="${carte.id}"/>
            </c:if>

            <div class="form-card-body">

                <%-- Nom de la pathologie --%>
                <div class="form-group">
                    <label>Nom de la pathologie <span class="required">*</span></label>
                    <input type="text" name="nom" value="${carte.nom}"
                           placeholder="ex: Appendicite aiguë" required/>
                </div>

                <%-- Branche + Spécialité filtrée --%>
                <div class="form-row">
                    <div class="form-group">
                        <label>Branche médicale <span class="required">*</span></label>
                        <select id="selectBranche" onchange="filtrerSpecialites()">
                            <option value="">-- Choisir une branche --</option>
                            <c:forEach var="br" items="${branches}">
                                <option value="${br.id}">${br.nom}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Spécialité <span class="required">*</span></label>
                        <select name="specialiteId" id="selectSpecialite" required>
                            <option value="">-- Choisir d'abord une branche --</option>
                            <c:forEach var="sp" items="${specialites}">
                                <option value="${sp.id}"
                                        data-branche="${sp.brancheId}"
                                        <c:if test="${carte.specialiteId == sp.id}">selected</c:if>>
                                    ${sp.nom}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>

                <div class="divider">
                    <span class="divider-label">Anatomie / Localisation</span>
                    <div class="divider-line"></div>
                </div>

                <%-- Catégorie + Appareil + Localisation --%>
                <div class="form-row-3">
                    <div class="form-group">
                        <label>Catégorie</label>
                        <input type="text" name="categorie" value="${carte.categorie}"
                               placeholder="ex: Zone parenchymateuse"/>
                    </div>
                    <div class="form-group">
                        <label>Appareil</label>
                        <input type="text" name="appareil" value="${carte.appareil}"
                               placeholder="ex: Appareil urinaire"/>
                    </div>
                    <div class="form-group">
                        <label>Localisation</label>
                        <input type="text" name="localisation" value="${carte.localisation}"
                               placeholder="ex: Partie profonde du rein"/>
                    </div>
                </div>

                <%-- Fonction + Contexte --%>
                <div class="form-row">
                    <div class="form-group">
                        <label>Fonction</label>
                        <textarea name="fonction"
                                  placeholder="Rôle physiologique...">${carte.fonction}</textarea>
                    </div>
                    <div class="form-group">
                        <label>Contexte</label>
                        <textarea name="contexte"
                                  placeholder="Contexte clinique...">${carte.contexte}</textarea>
                    </div>
                </div>

                <div class="divider">
                    <span class="divider-label">Contenu clinique</span>
                    <div class="divider-line"></div>
                </div>

                <div class="form-group">
                    <label>Définition <span class="required">*</span></label>
                    <textarea name="definition"
                              placeholder="Description clinique de la pathologie..."
                              required>${carte.definition}</textarea>
                </div>

                <div class="form-group">
                    <label>Signes cliniques <span class="required">*</span></label>
                    <textarea name="signesCliniques"
                              placeholder="Symptômes principaux..."
                              required>${carte.signesCliniques}</textarea>
                </div>

                <div class="divider">
                    <span class="divider-label">Pédagogie</span>
                    <div class="divider-line"></div>
                </div>

                <div class="form-group">
                    <label>Pièges</label>
                    <textarea name="pieges"
                              placeholder="Erreurs fréquentes à éviter...">${carte.pieges}</textarea>
                </div>

                <div class="form-group" style="margin-bottom:0">
                    <label>Résumé</label>
                    <textarea name="resume"
                              placeholder="Points clés à retenir...">${carte.resume}</textarea>
                </div>

            </div>

            <div class="form-footer">
                <button type="submit" class="btn-save">
                    <c:choose>
                        <c:when test="${carte.id != 0}">Enregistrer</c:when>
                        <c:otherwise>Ajouter la carte</c:otherwise>
                    </c:choose>
                </button>
                <a href="cartes" class="btn-cancel">Annuler</a>
            </div>
        </form>
    </div>
</div>

<script>
    // Toutes les spécialités avec leur branche (générées côté serveur)
    var toutesSpecialites = [];
    document.querySelectorAll('#selectSpecialite option[data-branche]').forEach(function(opt) {
        toutesSpecialites.push({
            value:    opt.value,
            label:    opt.textContent.trim(),
            branche:  opt.getAttribute('data-branche'),
            selected: opt.hasAttribute('selected')
        });
    });

    window.addEventListener('DOMContentLoaded', function() {
        var selectSp = document.getElementById('selectSpecialite');

        // En mode édition : pré-sélectionner la branche correspondante
        var selectedOpt = selectSp.querySelector('option[selected]');
        if (selectedOpt && selectedOpt.getAttribute('data-branche')) {
            var brancheId = selectedOpt.getAttribute('data-branche');
            document.getElementById('selectBranche').value = brancheId;
            filtrerSpecialites(selectedOpt.value);
        }
    });

    function filtrerSpecialites(valeurAConserver) {
        var brancheId = document.getElementById('selectBranche').value;
        var selectSp  = document.getElementById('selectSpecialite');

        // Vider et reconstruire les options
        selectSp.innerHTML = '';

        var optDefault = document.createElement('option');
        optDefault.value = '';
        optDefault.textContent = brancheId
            ? '-- Choisir une spécialité --'
            : '-- Choisir d\'abord une branche --';
        selectSp.appendChild(optDefault);

        if (!brancheId) return;

        var found = false;
        toutesSpecialites.forEach(function(sp) {
            if (sp.branche === brancheId) {
                var opt = document.createElement('option');
                opt.value = sp.value;
                opt.textContent = sp.label;
                opt.setAttribute('data-branche', sp.branche);
                // Conserver la sélection si on édite
                if (valeurAConserver && sp.value === valeurAConserver) {
                    opt.selected = true;
                    found = true;
                }
                selectSp.appendChild(opt);
            }
        });

        if (!found) selectSp.value = '';
    }
</script>
</body>
</html>