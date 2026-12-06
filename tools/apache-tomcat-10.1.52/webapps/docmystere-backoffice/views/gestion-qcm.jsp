<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — QCM</title>
    <style>
        *{box-sizing:border-box;margin:0;padding:0}
        body{font-family:'Segoe UI',Arial,sans-serif;background:#0d0d1a;color:#fff;min-height:100vh}
        header{padding:20px 32px;display:flex;justify-content:space-between;align-items:center}
        .header-title{font-size:24px;font-weight:900;color:#F4A622}
        .btn-back{color:#7070a0;text-decoration:none;font-size:13px;padding:8px 18px;border:1px solid #2e2e5a;border-radius:50px;transition:all .2s;font-weight:600}
        .btn-back:hover{border-color:#F4A622;color:#F4A622}
        .container{max-width:1100px;margin:0 auto;padding:0 24px 48px}
        .page-layout{display:flex;gap:24px;align-items:flex-start}
        .page-main{flex:1;min-width:0}
        .aide-side{width:260px;flex-shrink:0;position:sticky;top:20px}
        .aide-box{background:#1a1a35;border-left:4px solid #F4A622;border-radius:0 14px 14px 0;padding:16px 18px}
        .aide-box h3{color:#F4A622;font-size:13px;margin-bottom:10px}
        .aide-box ul{padding-left:16px;color:#9090b0;font-size:12px;line-height:1.9}
        .aide-box ul li{margin-bottom:4px}
        .aide-box ul li strong{color:#fff}
        .info-card{background:#1e1e3a;border-radius:18px;padding:18px 22px;border:1px solid #2e2e5a;margin-bottom:24px;display:flex;align-items:center;gap:14px}
        .info-card-icon{width:46px;height:46px;background:rgba(244,166,34,.15);border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:22px;flex-shrink:0}
        .info-carte-nom{font-size:17px;font-weight:800;color:#fff}
        .info-carte-sp{font-size:12px;color:#F4A622;margin-top:3px;font-weight:600}
        .add-card{background:#1e1e3a;border-radius:24px;border:1px solid #2e2e5a;overflow:hidden;margin-bottom:28px}
        .add-card-header{background:#252550;padding:16px 24px;border-bottom:1px solid #2e2e5a;display:flex;align-items:center;justify-content:space-between}
        .add-card-title{font-size:16px;font-weight:800;color:#fff}
        .badge-edit-mode{background:rgba(88,166,255,.15);color:#58a6ff;border:1px solid rgba(88,166,255,.3);padding:4px 12px;border-radius:50px;font-size:11px;font-weight:700;display:none}
        .add-card-body{padding:22px 24px}
        .form-group{margin-bottom:18px}
        label{display:block;color:#7070a0;font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:8px}
        .required{color:#F4A622;margin-left:3px}
        input[type=text],textarea{width:100%;padding:12px 14px;background:#0d0d1a;border:1.5px solid #2e2e5a;border-radius:12px;color:#fff;font-size:14px;font-family:'Segoe UI',Arial,sans-serif;outline:none;transition:border-color .25s}
        input:focus,textarea:focus{border-color:#F4A622}
        input::placeholder,textarea::placeholder{color:#404060}
        textarea{height:70px;resize:vertical}
        .image-upload-zone{border:2px dashed #2e2e5a;border-radius:12px;padding:18px;text-align:center;cursor:pointer;transition:border-color .2s;position:relative}
        .image-upload-zone:hover{border-color:#F4A622}
        .image-upload-zone input[type=file]{position:absolute;inset:0;opacity:0;cursor:pointer;width:100%;height:100%}
        .image-upload-label{color:#7070a0;font-size:13px}
        .image-upload-label span{color:#F4A622;font-weight:700}
        .image-preview{margin-top:10px;display:none}
        .image-preview img{max-width:100%;max-height:180px;border-radius:8px;border:1px solid #2e2e5a}
        .image-info{font-size:11px;color:#7070a0;margin-top:4px}
        .choix-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:10px}
        .choix-counter{font-size:12px;color:#7070a0}
        .choix-counter span{color:#F4A622;font-weight:700}
        .choix-grid{display:flex;flex-direction:column;gap:10px}
        .choix-row{display:flex;align-items:center;gap:10px}
        .choix-check{position:relative;flex-shrink:0}
        .choix-check input[type=checkbox]{display:none}
        .check-btn{width:28px;height:28px;border-radius:8px;border:2px solid #2e2e5a;display:flex;align-items:center;justify-content:center;cursor:pointer;transition:all .2s;font-size:12px;color:#7070a0;font-weight:700}
        .choix-check input[type=checkbox]:checked + .check-btn{background:#2ECC9A;border-color:#2ECC9A;color:#0d0d1a}
        .choix-label{font-size:11px;color:#7070a0;font-weight:700;width:24px;flex-shrink:0;text-align:center}
        .choix-input{flex:1}
        .btn-add-choix{background:transparent;border:1.5px dashed #2e2e5a;color:#7070a0;border-radius:50px;padding:8px 18px;font-size:13px;font-weight:700;cursor:pointer;transition:all .2s;width:100%;margin-top:8px}
        .btn-add-choix:hover{border-color:#F4A622;color:#F4A622}
        .btn-add-choix:disabled{opacity:0.3;cursor:not-allowed}
        .btn-remove-choix{background:transparent;border:none;color:#ff6b6b;cursor:pointer;font-size:16px;padding:4px;flex-shrink:0}
        .choix-hint{font-size:10px;color:#7070a0;margin-top:6px;font-style:italic}
        .add-card-footer{padding:16px 24px;border-top:1px solid #2e2e5a;display:flex;gap:10px}
        .btn-add-q{flex:1;padding:13px;background:#F4A622;color:#0d0d1a;border:none;border-radius:50px;font-size:14px;font-weight:800;cursor:pointer;transition:background .2s}
        .btn-add-q:hover{background:#d4891a}
        .btn-cancel-edit{padding:13px 24px;background:transparent;color:#7070a0;border:1.5px solid #2e2e5a;border-radius:50px;font-size:14px;font-weight:700;cursor:pointer;transition:all .2s;display:none}
        .btn-cancel-edit:hover{border-color:#7070a0;color:#fff}
        .questions-section{margin-top:4px}
        .section-label{font-size:11px;color:#7070a0;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:14px}
        .q-card{background:#1e1e3a;border-radius:18px;border:1px solid #2e2e5a;overflow:hidden;margin-bottom:12px;transition:border-color .2s}
        .q-card.en-edition{border-color:#58a6ff}
        .q-header{padding:14px 18px;display:flex;align-items:flex-start;justify-content:space-between;gap:12px}
        .q-enonce{font-size:14px;font-weight:700;color:#fff;flex:1}
        .q-image{padding:0 18px 10px}
        .q-image img{max-width:100%;max-height:160px;border-radius:8px;border:1px solid #2e2e5a}
        .q-actions{display:flex;gap:6px;flex-shrink:0}
        .btn-edit-q{background:rgba(88,166,255,.1);color:#58a6ff;border:1px solid rgba(88,166,255,.3);padding:5px 12px;border-radius:50px;font-size:11px;font-weight:700;cursor:pointer;transition:all .2s}
        .btn-edit-q:hover{background:rgba(88,166,255,.25)}
        .btn-del-q{background:rgba(231,76,60,.1);color:#ff6b6b;border:1px solid rgba(231,76,60,.3);padding:5px 12px;border-radius:50px;font-size:11px;font-weight:700;cursor:pointer;transition:all .2s}
        .btn-del-q:hover{background:rgba(231,76,60,.25)}
        .q-choix{padding:0 18px 14px}
        .choix-item{display:flex;align-items:center;gap:10px;padding:8px 12px;border-radius:10px;margin-bottom:6px;border:1px solid #2e2e5a}
        .choix-item.bonne{border-color:rgba(46,204,154,.4);background:rgba(46,204,154,.08)}
        .choix-bullet{width:20px;height:20px;border-radius:6px;background:#2e2e5a;display:flex;align-items:center;justify-content:center;font-size:10px;font-weight:700;flex-shrink:0}
        .choix-item.bonne .choix-bullet{background:#2ECC9A;color:#0d0d1a}
        .choix-texte{font-size:13px;color:#c9d1d9}
        .choix-item.bonne .choix-texte{color:#2ECC9A;font-weight:600}
        .badge-bonne{background:rgba(46,204,154,.2);color:#2ECC9A;font-size:10px;padding:2px 8px;border-radius:50px;font-weight:700;margin-left:auto}
        .empty-q{text-align:center;padding:40px;color:#7070a0;font-size:14px}
        .confirm-overlay{display:none;position:fixed;inset:0;background:rgba(0,0,0,.8);z-index:999;justify-content:center;align-items:center}
        .confirm-overlay.show{display:flex}
        .confirm-box{background:#1e1e3a;border:1px solid #2e2e5a;border-radius:20px;padding:28px 32px;width:420px;box-shadow:0 20px 60px rgba(0,0,0,.6);animation:popIn .2s ease}
        @keyframes popIn{from{opacity:0;transform:scale(.92)}to{opacity:1;transform:scale(1)}}
        .confirm-icon{font-size:36px;text-align:center;margin-bottom:12px}
        .confirm-title{font-size:16px;font-weight:800;color:#fff;text-align:center;margin-bottom:6px}
        .confirm-msg{font-size:13px;color:#8b949e;text-align:center;margin-bottom:14px}
        .cascade-warning{background:rgba(231,76,60,.08);border:1px solid rgba(231,76,60,.25);border-radius:12px;padding:12px 14px;margin-bottom:20px;font-size:12px;color:#ff9999;line-height:1.8}
        .confirm-actions{display:flex;gap:10px}
        .confirm-ok{flex:1;padding:12px;background:#e74c3c;color:#fff;border:none;border-radius:50px;font-size:13px;font-weight:800;cursor:pointer}
        .confirm-ok:hover{background:#c0392b}
        .confirm-cancel{flex:1;padding:12px;background:transparent;color:#8b949e;border:1.5px solid #2e2e5a;border-radius:50px;font-size:13px;font-weight:700;cursor:pointer}
        .confirm-cancel:hover{border-color:#8b949e;color:#fff}
        .alert{padding:13px 18px;border-radius:10px;margin-bottom:18px;font-size:13px;font-weight:600}
        .alert-success{background:rgba(46,204,154,.1);color:#2ECC9A;border:1px solid rgba(46,204,154,.3)}
        .alert-error{background:rgba(231,76,60,.1);color:#ff6b6b;border:1px solid rgba(231,76,60,.3)}
    </style>
</head>
<body>
<header>
    <div class="header-title">❓ Questions QCM</div>
    <a href="cartes" class="btn-back">← Retour</a>
</header>

<div class="container">

    <c:if test="${not empty msg}">
        <div class="alert alert-success">${msg}</div>
    </c:if>
    <c:if test="${not empty erreur}">
        <div class="alert alert-error">${erreur}</div>
    </c:if>

    <div class="page-layout">
        <div class="page-main">

            <div class="info-card">
                <div class="info-card-icon">🩺</div>
                <div>
                    <div class="info-carte-nom">${carte.nom}</div>
                    <div class="info-carte-sp">${carte.specialiteNom}</div>
                </div>
            </div>

            <!-- Formulaire ajout / modification -->
            <div class="add-card" id="formCard">
                <div class="add-card-header">
                    <div class="add-card-title" id="formTitle">+ Ajouter une question</div>
                    <span class="badge-edit-mode" id="badgeEdit">✏️ Mode édition</span>
                </div>
                <form method="post" action="qcm" id="formQuestion" enctype="multipart/form-data">
                    <input type="hidden" name="carteId"       value="${carte.id}"/>
                    <input type="hidden" name="questionId"    id="questionId"    value=""/>
                    <input type="hidden" name="ancienneImage" id="ancienneImage" value=""/>

                    <div class="add-card-body">

                        <%-- ✅ Pré-remplissage mode édition — chargé par le servlet via action=edit
                             On utilise EL directement dans les strings JS pour éviter
                             les problèmes d'apostrophes dans les attributs HTML data-* --%>
                        <c:if test="${not empty questionEdit}">
                        <script>
                            window.addEventListener('load', function() {

                                // IDs et champs cachés
                                document.getElementById('questionId').value    = '${questionEdit.id}';
                                document.getElementById('ancienneImage').value = '${not empty questionEdit.imagePath ? questionEdit.imagePath : ""}';

                                // ✅ Template literal pour gérer les apostrophes dans l'énoncé
                                document.getElementById('champEnonce').value = `<c:out value="${fn:escapeXml(questionEdit.enonce)}"/>`;

                                // Image existante
                                var imgPath = '${not empty questionEdit.imagePath ? questionEdit.imagePath : ""}';
                                if (imgPath) {
                                    document.getElementById('previewImg').src = '${pageContext.request.contextPath}/uploads/questions/' + imgPath;
                                    document.getElementById('imageName').textContent = 'Image actuelle';
                                    document.getElementById('imagePreview').style.display = 'block';
                                }

                                // ✅ Choix injectés côté serveur avec fn:escapeXml
                                // Template literals gèrent les apostrophes dans les textes
                                var choixData = [
                                    <c:forEach var="cr" items="${questionEdit.choix}" varStatus="cs">
                                    {
                                        texte: `<c:out value="${fn:escapeXml(cr.texte)}"/>`,
                                        bonne: ${cr.bonneReponse}
                                    }<c:if test="${!cs.last}">,</c:if>
                                    </c:forEach>
                                ];

                                // Reconstruire les choix
                                document.getElementById('choixGrid').innerHTML = '';
                                nbChoix = 0;
                                var nbARendre = Math.max(choixData.length, MIN_CHOIX);
                                for (var i = 0; i < nbARendre; i++) ajouterChoix();

                                for (var i = 0; i < choixData.length; i++) {
                                    var inp = document.querySelector('input[name="choix' + i + '"]');
                                    var chk = document.getElementById('check' + i);
                                    if (inp) inp.value = choixData[i].texte;
                                    if (chk && choixData[i].bonne) chk.checked = true;
                                }
                                updateCompteur();

                                // Passer en mode édition
                                document.getElementById('formTitle').textContent       = '✏️ Modifier la question';
                                document.getElementById('badgeEdit').style.display     = 'inline-block';
                                document.getElementById('btnSubmit').textContent       = 'Enregistrer les modifications';
                                document.getElementById('btnCancelEdit').style.display = 'inline-block';

                                document.getElementById('formCard').scrollIntoView({ behavior: 'smooth' });
                            });
                        </script>
                        </c:if>

                        <div class="form-group">
                            <label>Énoncé de la question <span class="required">*</span></label>
                            <textarea name="enonce" id="champEnonce"
                                      placeholder="Ex: Quel est le signe clinique caractéristique ?"
                                      required></textarea>
                        </div>

                        <div class="form-group">
                            <label>Image illustrative (optionnel — JPEG uniquement)</label>
                            <div class="image-upload-zone" id="uploadZone">
                                <input type="file" name="imageQuestion" id="imageInput"
                                       accept=".jpg,.jpeg,image/jpeg" onchange="previewImage(this)"/>
                                <div class="image-upload-label">
                                    Glissez une image ici ou <span>cliquez pour parcourir</span>
                                </div>
                                <div class="image-info">Format accepté : JPEG uniquement — Taille max : 2 Mo</div>
                            </div>
                            <div class="image-preview" id="imagePreview">
                                <img id="previewImg" src="" alt="Aperçu"/>
                                <div class="image-info" id="imageName"></div>
                                <button type="button" onclick="supprimerImage()"
                                        style="margin-top:6px;background:transparent;border:1px solid #ff6b6b;color:#ff6b6b;border-radius:50px;padding:4px 14px;font-size:12px;cursor:pointer;">
                                    Supprimer l'image
                                </button>
                            </div>
                        </div>

                        <div class="form-group">
                            <div class="choix-header">
                                <label style="margin:0">Choix de réponses <span class="required">*</span></label>
                                <div class="choix-counter">
                                    <span id="nbChoix">4</span>/10 choix —
                                    <span id="nbBonnes">0</span> bonne(s) réponse(s)
                                </div>
                            </div>
                            <div class="choix-hint">Cochez les cases vertes pour les bonnes réponses. Min 4, max 10.</div>
                            <br/>
                            <div class="choix-grid" id="choixGrid"></div>
                            <button type="button" class="btn-add-choix" id="btnAddChoix" onclick="ajouterChoix()">
                                + Ajouter un choix
                            </button>
                        </div>
                    </div>

                    <div class="add-card-footer">
                        <button type="submit" class="btn-add-q" id="btnSubmit">
                            Ajouter la question
                        </button>
                        <button type="button" class="btn-cancel-edit" id="btnCancelEdit"
                                onclick="annulerEdition()">
                            Annuler
                        </button>
                    </div>
                </form>
            </div>

            <!-- Questions existantes -->
            <div class="questions-section">
                <div class="section-label">
                    Questions existantes (<c:out value="${questions.size()}"/>)
                </div>
                <c:choose>
                    <c:when test="${empty questions}">
                        <div class="empty-q">Aucune question pour l'instant.</div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="q" items="${questions}" varStatus="st">
                            <div class="q-card" id="qcard-${q.id}">
                                <div class="q-header">
                                    <div class="q-enonce">
                                        <span style="color:#F4A622;margin-right:8px">${st.index + 1}.</span>
                                        <c:out value="${q.enonce}"/>
                                    </div>
                                    <div class="q-actions">
                                        <%-- ✅ Modifier via servlet — évite les problèmes
                                             d'apostrophes dans les data-attributes HTML --%>
                                        <button class="btn-edit-q"
                                                onclick="window.location='qcm?action=edit&id=${q.id}&carteId=${carte.id}'">
                                            ✏️ Modifier
                                        </button>
                                        <button class="btn-del-q"
                                                onclick="confirmerSuppression('${pageContext.request.contextPath}/qcm?action=delete&id=${q.id}&carteId=${carte.id}')">
                                            🗑 Supprimer
                                        </button>
                                    </div>
                                </div>

                                <c:if test="${not empty q.imagePath}">
                                    <div class="q-image">
                                        <img src="${pageContext.request.contextPath}/uploads/questions/${q.imagePath}"
                                             alt="Image de la question"/>
                                    </div>
                                </c:if>

                                <div class="q-choix">
                                    <c:forEach var="choix" items="${q.choix}">
                                        <div class="choix-item ${choix.bonneReponse ? 'bonne' : ''}">
                                            <div class="choix-bullet">${choix.bonneReponse ? '✓' : '○'}</div>
                                            <div class="choix-texte"><c:out value="${choix.texte}"/></div>
                                            <c:if test="${choix.bonneReponse}">
                                                <span class="badge-bonne">Bonne réponse</span>
                                            </c:if>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>

        </div>

        <!-- Aide sticky -->
        <div class="aide-side">
            <div class="aide-box">
                <h3>&#9432; Comment gérer les questions QCM</h3>
                <ul>
                    <li>Minimum <strong>4 choix</strong>, maximum <strong>10 choix</strong>.</li>
                    <li>Cochez les cases vertes pour les <strong>bonnes réponses</strong>.</li>
                    <li>Une question peut avoir <strong>0 bonne réponse</strong>.</li>
                    <li>Cliquez <strong>✏️ Modifier</strong> pour éditer une question existante.</li>
                    <li>L'image JPEG est <strong>optionnelle</strong>.</li>
                    <li>Le barème est configuré dans <strong>Gestion Barème</strong>.</li>
                </ul>
            </div>
        </div>
    </div>
</div>

<!-- Modal confirmation suppression -->
<div class="confirm-overlay" id="confirmModal">
    <div class="confirm-box">
        <div class="confirm-icon">⚠️</div>
        <div class="confirm-title">Supprimer cette question</div>
        <div class="confirm-msg">Cette action est irréversible.</div>
        <div class="cascade-warning">
            <strong style="color:#ff6b6b">⚠️ Suppression en cascade :</strong><br>
            • Tous les <strong>choix de réponses</strong> liés seront supprimés.
        </div>
        <div class="confirm-actions">
            <button class="confirm-ok" id="confirmOk">🗑 Supprimer quand même</button>
            <button class="confirm-cancel" onclick="fermerConfirm()">Annuler</button>
        </div>
    </div>
</div>

<script>
    const LABELS    = ['A','B','C','D','E','F','G','H','I','J'];
    const MIN_CHOIX = 4;
    const MAX_CHOIX = 10;
    let nbChoix = 0;

    window.onload = function() {
        // Initialise les choix vides uniquement si pas en mode édition
        // (en mode édition le bloc c:if questionEdit le fait déjà)
        var isEdit = document.getElementById('questionId').value !== '';
        if (!isEdit) {
            for (let i = 0; i < MIN_CHOIX; i++) ajouterChoix();
        }
    };

    // Annuler l'édition — recharge la page en mode ajout
    function annulerEdition() {
        window.location = 'qcm?carteId=' + document.querySelector('input[name="carteId"]').value;
    }

    function ajouterChoix() {
        if (nbChoix >= MAX_CHOIX) return;
        var index     = nbChoix;
        var label     = LABELS[index];
        var canRemove = index >= MIN_CHOIX;
        var row       = document.createElement('div');
        row.className = 'choix-row';
        row.id        = 'choixRow' + index;
        var html = '<span class="choix-label">' + label + '</span>'
            + '<div class="choix-check">'
            + '<input type="checkbox" name="bonneReponse" value="' + index + '"'
            + ' id="check' + index + '" onchange="updateCompteur()"/>'
            + '<label class="check-btn" for="check' + index + '">✓</label>'
            + '</div>'
            + '<div class="choix-input">'
            + '<input type="text" name="choix' + index + '"'
            + ' placeholder="Réponse ' + label + (index < MIN_CHOIX ? ' (obligatoire)' : '') + '"'
            + (index < MIN_CHOIX ? ' required' : '') + ' />'
            + '</div>';
        if (canRemove) {
            html += '<button type="button" class="btn-remove-choix"'
                 + ' onclick="supprimerChoix(' + index + ')">✕</button>';
        }
        row.innerHTML = html;
        document.getElementById('choixGrid').appendChild(row);
        nbChoix++;
        updateCompteur();
        document.getElementById('btnAddChoix').disabled = nbChoix >= MAX_CHOIX;
    }

    function supprimerChoix(index) {
        if (nbChoix <= MIN_CHOIX) { alert('Minimum ' + MIN_CHOIX + ' choix requis.'); return; }
        document.getElementById('choixRow' + index).remove();
        nbChoix--;
        updateCompteur();
        document.getElementById('btnAddChoix').disabled = false;
    }

    function updateCompteur() {
        var bonnes = document.querySelectorAll('input[name="bonneReponse"]:checked').length;
        document.getElementById('nbChoix').textContent  = nbChoix;
        document.getElementById('nbBonnes').textContent = bonnes;
    }

    function previewImage(input) {
        if (input.files && input.files[0]) {
            var file = input.files[0];
            if (!file.type.includes('jpeg') && !file.name.toLowerCase().endsWith('.jpg')) {
                alert('Seuls les fichiers JPEG sont acceptés.'); input.value = ''; return;
            }
            if (file.size > 2 * 1024 * 1024) {
                alert('La taille de l\'image ne doit pas dépasser 2 Mo.'); input.value = ''; return;
            }
            var reader = new FileReader();
            reader.onload = function(e) {
                document.getElementById('previewImg').src = e.target.result;
                document.getElementById('imageName').textContent =
                    file.name + ' (' + (file.size / 1024).toFixed(1) + ' Ko)';
                document.getElementById('imagePreview').style.display = 'block';
            };
            reader.readAsDataURL(file);
        }
    }

    function supprimerImage() {
        document.getElementById('imageInput').value    = '';
        document.getElementById('ancienneImage').value = '';
        document.getElementById('imagePreview').style.display = 'none';
        document.getElementById('previewImg').src      = '';
    }

    document.getElementById('formQuestion').addEventListener('submit', function(e) {
        for (var i = 0; i < MIN_CHOIX; i++) {
            var input = document.querySelector('input[name="choix' + i + '"]');
            if (input && !input.value.trim()) {
                e.preventDefault();
                alert('Les ' + MIN_CHOIX + ' premiers choix sont obligatoires.');
                return;
            }
        }
    });

    var _confirmUrl = '';
    function confirmerSuppression(url) {
        _confirmUrl = url;
        document.getElementById('confirmModal').classList.add('show');
        document.getElementById('confirmOk').onclick = function() {
            window.location.href = _confirmUrl;
        };
    }
    function fermerConfirm() {
        document.getElementById('confirmModal').classList.remove('show');
    }
</script>
</body>
</html>