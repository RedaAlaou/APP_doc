<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — Mes cartes</title>
    <style>
        *{box-sizing:border-box;margin:0;padding:0}
        body{font-family:'Segoe UI',Arial,sans-serif;background:#0d0d1a;color:#fff;min-height:100vh;display:flex;flex-direction:column}
        header{padding:16px 32px;display:flex;justify-content:space-between;align-items:center;border-bottom:1px solid #1e1e3a}
        .header-left{display:flex;align-items:center;gap:12px}
        .logo-dot{width:32px;height:32px;background:#F4A622;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:16px}
        .app-name{font-size:16px;font-weight:700;color:#fff}
        .app-name span{color:#F4A622}
        .header-right{display:flex;align-items:center;gap:10px}
        .badge-user{background:#1e1e3a;border:1px solid #2e2e5a;padding:6px 14px;border-radius:50px;font-size:12px;color:#B0B0C0;display:flex;align-items:center;gap:6px}
        .badge-user span{color:#fff;font-weight:700}
        .btn-profil{color:#2ECC9A;text-decoration:none;font-size:12px;padding:6px 14px;border:1px solid rgba(46,204,154,.3);border-radius:50px;transition:all .2s;font-weight:600}
        .btn-profil:hover{background:rgba(46,204,154,.1)}
        .btn-logout{color:#7070a0;text-decoration:none;font-size:12px;padding:6px 14px;border:1px solid #2e2e5a;border-radius:50px;transition:all .2s}
        .btn-logout:hover{border-color:#F4A622;color:#F4A622}
        .layout{display:flex;flex:1;min-height:0}
        .sidebar{width:220px;background:#1e1e3a;border-right:1px solid #2e2e5a;padding:20px 12px;flex-shrink:0}
        .sidebar-title{font-size:10px;font-weight:700;color:#7070a0;text-transform:uppercase;letter-spacing:1.2px;padding:0 8px;margin-bottom:10px}
        .sidebar-link{display:flex;align-items:center;gap:10px;padding:10px 12px;border-radius:10px;text-decoration:none;color:#8b949e;font-size:13px;font-weight:600;transition:all .2s;margin-bottom:4px}
        .sidebar-link:hover{background:#252550;color:#fff}
        .sidebar-link.active{background:rgba(244,166,34,.12);color:#F4A622;border:1px solid rgba(244,166,34,.2)}
        .sidebar-icon{width:28px;height:28px;border-radius:8px;display:flex;align-items:center;justify-content:center;font-size:14px;flex-shrink:0}
        .icon-cartes{background:rgba(46,204,154,.15)}
        .icon-bareme{background:rgba(244,166,34,.15)}
        .main{flex:1;padding:28px 24px 48px;overflow-y:auto}
        .page-title{font-size:26px;font-weight:900;color:#F4A622;margin-bottom:20px}
        .btn-add{display:inline-flex;align-items:center;gap:8px;background:#2ECC9A;color:#0d0d1a;padding:11px 22px;border-radius:50px;text-decoration:none;font-size:13px;font-weight:800;transition:background .2s;margin-bottom:20px}
        .btn-add:hover{background:#27b589}
        .section-label{font-size:11px;color:#7070a0;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:14px}
        .carte-list{display:flex;flex-direction:column;gap:10px}
        .carte-item{background:#1e1e3a;border-radius:18px;padding:16px 20px;display:flex;align-items:center;gap:14px;border:1px solid #2e2e5a;transition:background .2s}
        .carte-item:hover{background:#252550}
        .carte-id{font-size:13px;color:#7070a0;font-weight:700;min-width:28px}
        .carte-icon{width:46px;height:46px;border-radius:12px;display:flex;align-items:center;justify-content:center;font-size:22px;flex-shrink:0;background:rgba(244,166,34,.12);border:1px solid rgba(244,166,34,.2)}
        .carte-info{flex:1;min-width:0}
        .carte-nom{font-size:16px;font-weight:700;color:#fff;margin-bottom:3px}
        .carte-def{font-size:12px;color:#7070a0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;max-width:380px}
        .badge-sp{padding:4px 12px;border-radius:50px;font-size:11px;font-weight:700;flex-shrink:0}
        .sp-default{background:rgba(176,176,192,.15);color:#B0B0C0}
        .carte-actions{display:flex;gap:6px;flex-shrink:0;flex-wrap:wrap;justify-content:flex-end}
        .btn-action{padding:6px 14px;border-radius:50px;text-decoration:none;font-size:11px;font-weight:700;transition:all .2s;border:1px solid;cursor:pointer;background:transparent}
        .btn-view{color:#bd93f9;border-color:rgba(155,89,182,.3)}
        .btn-view:hover{background:rgba(155,89,182,.15)}
        .btn-edit{color:#58a6ff;border-color:rgba(88,166,255,.3)}
        .btn-edit:hover{background:rgba(88,166,255,.15)}
        .btn-diff{color:#2ECC9A;border-color:rgba(46,204,154,.3)}
        .btn-diff:hover{background:rgba(46,204,154,.15)}
        .btn-qcm{color:#F4A622;border-color:rgba(244,166,34,.3)}
        .btn-qcm:hover{background:rgba(244,166,34,.15)}
        .btn-delete{color:#ff6b6b;border-color:rgba(231,76,60,.3)}
        .btn-delete:hover{background:rgba(231,76,60,.15)}
        .empty{text-align:center;padding:80px 20px;color:#7070a0}
        .empty-icon{font-size:48px;margin-bottom:16px}
        .modal-overlay{display:none;position:fixed;inset:0;background:rgba(0,0,0,.8);z-index:998;justify-content:center;align-items:center;padding:20px}
        .modal-overlay.show{display:flex}
        .modal-box{background:#1e1e3a;border:1px solid #2e2e5a;border-radius:24px;width:100%;max-width:680px;max-height:90vh;overflow-y:auto;box-shadow:0 24px 80px rgba(0,0,0,.7);animation:popIn .2s ease}
        @keyframes popIn{from{opacity:0;transform:scale(.94)}to{opacity:1;transform:scale(1)}}
        .modal-header{padding:20px 24px 16px;display:flex;align-items:flex-start;justify-content:space-between;border-bottom:1px solid #2e2e5a;position:sticky;top:0;background:#1e1e3a;z-index:1}
        .modal-titre{font-size:20px;font-weight:900;color:#fff;margin-bottom:4px}
        .modal-sp{font-size:12px;color:#F4A622;font-weight:700}
        .modal-close{background:transparent;border:1.5px solid #2e2e5a;color:#7070a0;width:32px;height:32px;border-radius:50%;cursor:pointer;font-size:16px;display:flex;align-items:center;justify-content:center;transition:all .2s;flex-shrink:0}
        .modal-close:hover{border-color:#ff6b6b;color:#ff6b6b}
        .modal-body{padding:20px 24px 24px}
        .modal-tags{display:flex;flex-direction:column;gap:8px;margin-bottom:20px}
        .tag-item{display:flex;align-items:center;gap:10px}
        .tag-label{font-size:10px;font-weight:700;color:#7070a0;text-transform:uppercase;letter-spacing:1px;min-width:90px;flex-shrink:0}
        .tag{padding:4px 12px;border-radius:50px;font-size:11px;font-weight:700}
        .tag-cat{background:rgba(88,166,255,.15);color:#58a6ff}
        .tag-app{background:rgba(46,204,154,.15);color:#2ECC9A}
        .tag-loc{background:rgba(244,166,34,.15);color:#F4A622}
        .tag-fonc{background:rgba(155,89,182,.15);color:#bd93f9}
        .modal-section{margin-bottom:18px}
        .modal-section-title{font-size:10px;font-weight:700;color:#7070a0;text-transform:uppercase;letter-spacing:1.2px;margin-bottom:8px;display:flex;align-items:center;gap:6px}
        .modal-section-title::before{content:'';display:inline-block;width:3px;height:12px;background:#F4A622;border-radius:2px}
        .modal-section-content{font-size:14px;color:#c9d1d9;line-height:1.7;background:#0d0d1a;padding:12px 16px;border-radius:12px;border:1px solid #2e2e5a}
        .modal-resume{background:rgba(244,166,34,.08);border:1px solid rgba(244,166,34,.2);border-radius:12px;padding:14px 16px}
        .modal-resume-title{font-size:10px;font-weight:700;color:#F4A622;text-transform:uppercase;letter-spacing:1.2px;margin-bottom:8px}
        .modal-resume-content{font-size:14px;color:#fff;line-height:1.7;font-weight:500}
        .modal-pieges{background:rgba(231,76,60,.06);border:1px solid rgba(231,76,60,.2);border-radius:12px;padding:14px 16px}
        .modal-pieges-title{font-size:10px;font-weight:700;color:#ff6b6b;text-transform:uppercase;letter-spacing:1.2px;margin-bottom:8px}
        .modal-pieges-content{font-size:14px;color:#ffb3b3;line-height:1.7}
        .confirm-overlay{display:none;position:fixed;inset:0;background:rgba(0,0,0,.8);z-index:999;justify-content:center;align-items:center}
        .confirm-overlay.show{display:flex}
        .confirm-box{background:#1e1e3a;border:1px solid #2e2e5a;border-radius:20px;padding:28px 32px;width:420px;box-shadow:0 20px 60px rgba(0,0,0,.6);animation:popIn .2s ease}
        .confirm-icon{font-size:36px;text-align:center;margin-bottom:12px}
        .confirm-title{font-size:16px;font-weight:800;color:#fff;text-align:center;margin-bottom:6px}
        .confirm-msg{font-size:13px;color:#8b949e;text-align:center;margin-bottom:14px;line-height:1.5}
        .cascade-warning{background:rgba(231,76,60,.08);border:1px solid rgba(231,76,60,.25);border-radius:12px;padding:12px 14px;margin-bottom:20px;font-size:12px;color:#ff9999;line-height:1.8;text-align:left}
        .confirm-actions{display:flex;gap:10px}
        .confirm-ok{flex:1;padding:12px;background:#e74c3c;color:#fff;border:none;border-radius:50px;font-size:13px;font-weight:800;cursor:pointer}
        .confirm-ok:hover{background:#c0392b}
        .confirm-cancel{flex:1;padding:12px;background:transparent;color:#8b949e;border:1.5px solid #2e2e5a;border-radius:50px;font-size:13px;font-weight:700;cursor:pointer}
        .confirm-cancel:hover{border-color:#8b949e;color:#fff}
    </style>
</head>
<body>

<%
    String currentPath = request.getServletPath();
    boolean isCartes = currentPath.contains("cartes") || currentPath.contains("qcm");
    boolean isBareme = currentPath.contains("bareme");
%>

<header>
    <div class="header-left">
        <div class="logo-dot">🕵️</div>
        <span class="app-name">Doc<span>Mystère</span></span>
    </div>
    <div class="header-right">
        <div class="badge-user">👨‍⚕️ <span>${personne.prenom} ${personne.nom}</span></div>
        <a href="profil" class="btn-profil">🔑 Mon profil</a>
        <a href="logout" class="btn-logout">Déconnexion</a>
    </div>
</header>

<div class="layout">
    <nav class="sidebar">
        <div class="sidebar-title">Enseignant</div>
        <a href="${pageContext.request.contextPath}/cartes"
           class="sidebar-link <%= isCartes ? "active" : "" %>">
            <div class="sidebar-icon icon-cartes">🩺</div>Cartes médicales
        </a>
        <a href="${pageContext.request.contextPath}/gestion-bareme"
           class="sidebar-link <%= isBareme ? "active" : "" %>">
            <div class="sidebar-icon icon-bareme">📊</div>Barème QCM
        </a>
    </nav>

    <div class="main">
        <div class="page-title">Mes cartes médicales</div>
        <a href="cartes?action=new" class="btn-add">+ Ajouter une carte</a>
        <div class="section-label">
            Mes pathologies (<c:out value="${cartes.size()}"/> cartes)
        </div>

        <c:choose>
            <c:when test="${empty cartes}">
                <div class="empty">
                    <div class="empty-icon">📋</div>
                    <p>Aucune carte médicale pour l'instant.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="carte-list">
                    <c:forEach var="carte" items="${cartes}">
                        <div class="carte-item">
                            <span class="carte-id">${carte.id}</span>

                            <%-- ✅ Icône commune à toutes les cartes --%>
                            <div class="carte-icon">🩺</div>

                            <div class="carte-info">
                                <div class="carte-nom">${carte.nom}</div>
                                <div class="carte-def">${carte.definition}</div>
                            </div>
                            <span class="badge-sp sp-default">${carte.specialiteNom}</span>
                            <div class="carte-actions">
                                <button class="btn-action btn-view"
                                    data-nom="${fn:escapeXml(carte.nom)}"
                                    data-sp="${fn:escapeXml(carte.specialiteNom)}"
                                    data-cat="${fn:escapeXml(carte.categorie)}"
                                    data-app="${fn:escapeXml(carte.appareil)}"
                                    data-loc="${fn:escapeXml(carte.localisation)}"
                                    data-fonc="${fn:escapeXml(carte.fonction)}"
                                    data-contexte="${fn:escapeXml(carte.contexte)}"
                                    data-def="${fn:escapeXml(carte.definition)}"
                                    data-signes="${fn:escapeXml(carte.signesCliniques)}"
                                    data-pieges="${fn:escapeXml(carte.pieges)}"
                                    data-resume="${fn:escapeXml(carte.resume)}">
                                    👁 Visualiser
                                </button>
                                <a href="cartes?action=edit&id=${carte.id}" class="btn-action btn-edit">✏️ Modifier</a>
                                <a href="differentiels?carteId=${carte.id}" class="btn-action btn-diff">🔗 Différentiels</a>
                                <a href="qcm?carteId=${carte.id}"           class="btn-action btn-qcm">❓ QCM</a>
                                <a href="#" class="btn-action btn-delete"
                                   onclick="confirmerSuppression('${pageContext.request.contextPath}/cartes?action=delete&id=${carte.id}', '${fn:escapeXml(carte.nom)}'); return false;">
                                   🗑 Supprimer
                                </a>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<!-- MODAL VISUALISATION -->
<div class="modal-overlay" id="modalVisualiser">
    <div class="modal-box">
        <div class="modal-header">
            <div>
                <div class="modal-titre" id="modalTitre"></div>
                <div class="modal-sp"    id="modalSp"></div>
            </div>
            <button class="modal-close" onclick="fermerModal()">✕</button>
        </div>
        <div class="modal-body">
            <div class="modal-tags" id="modalTags"></div>
            <div class="modal-section" id="sectionContexte">
                <div class="modal-section-title">Contexte clinique</div>
                <div class="modal-section-content" id="modalContexte"></div>
            </div>
            <div class="modal-section" id="sectionDefinition">
                <div class="modal-section-title">Définition</div>
                <div class="modal-section-content" id="modalDefinition"></div>
            </div>
            <div class="modal-section" id="sectionSignes">
                <div class="modal-section-title">Signes cliniques</div>
                <div class="modal-section-content" id="modalSignes"></div>
            </div>
            <div class="modal-pieges" id="sectionPieges" style="margin-bottom:16px">
                <div class="modal-pieges-title">⚠️ Pièges diagnostiques</div>
                <div class="modal-pieges-content" id="modalPieges"></div>
            </div>
            <div class="modal-resume" id="sectionResume">
                <div class="modal-resume-title">💡 Résumé à retenir</div>
                <div class="modal-resume-content" id="modalResume"></div>
            </div>
        </div>
    </div>
</div>

<!-- MODAL CONFIRMATION SUPPRESSION -->
<div class="confirm-overlay" id="confirmModal">
    <div class="confirm-box">
        <div class="confirm-icon">⚠️</div>
        <div class="confirm-title" id="confirmTitle">Confirmer la suppression</div>
        <div class="confirm-msg">Cette action est irréversible.</div>
        <div class="cascade-warning">
            <strong style="color:#ff6b6b">⚠️ Suppression en cascade :</strong><br>
            • Toutes les <strong>questions QCM</strong> de cette carte seront supprimées.<br>
            • Tous les <strong>choix de réponses</strong> liés seront supprimés.<br>
            • Tous les <strong>diagnostics différentiels</strong> liés seront supprimés.
        </div>
        <div class="confirm-actions">
            <button class="confirm-ok" id="confirmOk">🗑 Supprimer quand même</button>
            <button class="confirm-cancel" onclick="fermerConfirm()">Annuler</button>
        </div>
    </div>
</div>

<script>
document.addEventListener('DOMContentLoaded', function() {
    document.querySelectorAll('.btn-view').forEach(function(btn) {
        btn.addEventListener('click', function() {
            document.getElementById('modalTitre').textContent = btn.getAttribute('data-nom') || '';
            document.getElementById('modalSp').textContent    = btn.getAttribute('data-sp')  || '';
            var cat  = btn.getAttribute('data-cat')  || '';
            var app  = btn.getAttribute('data-app')  || '';
            var loc  = btn.getAttribute('data-loc')  || '';
            var fonc = btn.getAttribute('data-fonc') || '';
            var tagsHtml = '';
            if (cat)  tagsHtml += '<div class="tag-item"><span class="tag-label">Catégorie</span><span class="tag tag-cat">'     + cat  + '</span></div>';
            if (app)  tagsHtml += '<div class="tag-item"><span class="tag-label">Appareil</span><span class="tag tag-app">'      + app  + '</span></div>';
            if (loc)  tagsHtml += '<div class="tag-item"><span class="tag-label">Localisation</span><span class="tag tag-loc">'  + loc  + '</span></div>';
            if (fonc) tagsHtml += '<div class="tag-item"><span class="tag-label">Fonction</span><span class="tag tag-fonc">'     + fonc + '</span></div>';
            document.getElementById('modalTags').innerHTML = tagsHtml;
            setSection('sectionContexte',   'modalContexte',   btn.getAttribute('data-contexte'));
            setSection('sectionDefinition', 'modalDefinition', btn.getAttribute('data-def'));
            setSection('sectionSignes',     'modalSignes',     btn.getAttribute('data-signes'));
            setSection('sectionPieges',     'modalPieges',     btn.getAttribute('data-pieges'));
            setSection('sectionResume',     'modalResume',     btn.getAttribute('data-resume'));
            document.getElementById('modalVisualiser').classList.add('show');
        });
    });
    document.getElementById('modalVisualiser').addEventListener('click', function(e) {
        if (e.target === this) fermerModal();
    });
});

function setSection(sectionId, contentId, value) {
    var section = document.getElementById(sectionId);
    var content = document.getElementById(contentId);
    if (value && value.trim() !== '') {
        content.textContent = value;
        section.style.display = 'block';
    } else {
        section.style.display = 'none';
    }
}

function fermerModal() {
    document.getElementById('modalVisualiser').classList.remove('show');
}

var _confirmUrl = '';
function confirmerSuppression(url, nom) {
    _confirmUrl = url;
    document.getElementById('confirmTitle').textContent = 'Supprimer la carte : ' + nom;
    document.getElementById('confirmModal').classList.add('show');
    document.getElementById('confirmOk').onclick = function() { window.location.href = _confirmUrl; };
}
function fermerConfirm() {
    document.getElementById('confirmModal').classList.remove('show');
}
</script>
</body>
</html>