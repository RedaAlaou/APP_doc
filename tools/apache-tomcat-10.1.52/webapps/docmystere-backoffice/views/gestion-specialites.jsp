<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — Spécialités</title>
    <style>
        *{box-sizing:border-box;margin:0;padding:0}
        body{font-family:'Segoe UI',Arial,sans-serif;background:#0d0d1a;color:#fff;min-height:100vh;display:flex;flex-direction:column}
        header{padding:0 24px;height:56px;display:flex;align-items:center;justify-content:space-between;background:#161b22;border-bottom:1px solid #1e1e3a;flex-shrink:0}
        .header-left{display:flex;align-items:center;gap:10px}
        .logo-dot{width:28px;height:28px;background:#F4A622;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:14px}
        .app-name{font-size:15px;font-weight:700;color:#fff}
        .app-name span{color:#F4A622}
        .header-right{display:flex;align-items:center;gap:8px}
        .badge-admin{background:rgba(244,166,34,.15);color:#F4A622;border:1px solid rgba(244,166,34,.3);padding:4px 10px;border-radius:50px;font-size:11px;font-weight:700}
        .btn-logout{color:#7070a0;text-decoration:none;font-size:12px;padding:5px 12px;border:1px solid #2e2e5a;border-radius:50px;transition:all .2s}
        .btn-logout:hover{border-color:#F4A622;color:#F4A622}
        .layout{display:flex;flex:1;min-height:0}
        .sidebar{width:220px;background:#161b22;border-right:1px solid #1e1e3a;padding:20px 12px;flex-shrink:0}
        .sidebar-title{font-size:10px;font-weight:700;color:#7070a0;text-transform:uppercase;letter-spacing:1.2px;padding:0 8px;margin-bottom:10px}
        .sidebar-link{display:flex;align-items:center;gap:10px;padding:10px 12px;border-radius:10px;text-decoration:none;color:#8b949e;font-size:13px;font-weight:600;transition:all .2s;margin-bottom:4px}
        .sidebar-link:hover{background:#1e1e3a;color:#fff}
        .sidebar-link.active{background:rgba(244,166,34,.12);color:#F4A622;border:1px solid rgba(244,166,34,.2)}
        .sidebar-icon{width:28px;height:28px;border-radius:8px;display:flex;align-items:center;justify-content:center;font-size:14px;flex-shrink:0}
        .icon-ens{background:rgba(46,204,154,.15)}
        .icon-sp{background:rgba(88,166,255,.15)}
        .icon-br{background:rgba(244,166,34,.15)}
        .main{flex:1;padding:24px;overflow-y:auto;display:flex;gap:20px;align-items:flex-start}
        .form-card{width:360px;flex-shrink:0;background:#1e1e3a;border-radius:20px;border:1px solid #2e2e5a;overflow:hidden}
        .form-card-header{background:#252550;padding:14px 20px;border-bottom:1px solid #2e2e5a}
        .form-card-title{font-size:15px;font-weight:800;color:#fff}
        .form-card-body{padding:18px 20px}
        .form-group{margin-bottom:14px}
        label{display:block;color:#7070a0;font-size:10px;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:6px}
        .required{color:#F4A622}
        input[type=text],textarea,select{width:100%;padding:11px 13px;background:#0d0d1a;border:1.5px solid #2e2e5a;border-radius:10px;color:#fff;font-size:13px;outline:none;transition:border-color .2s;font-family:'Segoe UI',Arial,sans-serif}
        input:focus,textarea:focus,select:focus{border-color:#58a6ff}
        input::placeholder,textarea::placeholder{color:#404060}
        textarea{height:70px;resize:vertical}
        select option{background:#1e1e3a}
        input[type=file]{color:#8b949e;font-size:12px;margin-top:6px}
        .form-footer{padding:14px 20px;border-top:1px solid #2e2e5a;display:flex;gap:8px}
        .btn-save{flex:1;padding:11px;background:#58a6ff;color:#0d0d1a;border:none;border-radius:50px;font-size:13px;font-weight:800;cursor:pointer;transition:background .2s}
        .btn-save:hover{background:#388bfd}
        .btn-cancel{padding:11px 16px;background:transparent;color:#7070a0;border:1.5px solid #2e2e5a;border-radius:50px;text-decoration:none;font-size:13px;font-weight:700;transition:all .2s}
        .btn-cancel:hover{border-color:#7070a0;color:#fff}
        .list-section{flex:1}
        .page-title{font-size:22px;font-weight:900;color:#58a6ff;margin-bottom:16px}
        .section-label{font-size:10px;color:#7070a0;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:10px}
        .liste{display:flex;flex-direction:column;gap:8px}
        .item{background:#1e1e3a;border-radius:14px;padding:13px 16px;display:flex;align-items:center;gap:12px;border:1px solid #2e2e5a;transition:background .2s}
        .item:hover{background:#252550}
        .item-icon{width:38px;height:38px;border-radius:50%;background:rgba(88,166,255,.15);display:flex;align-items:center;justify-content:center;font-size:16px;flex-shrink:0;overflow:hidden}
        .item-icon img{width:38px;height:38px;object-fit:cover;border-radius:50%}
        .item-info{flex:1}
        .item-nom{font-size:14px;font-weight:700;color:#fff}
        .item-branch{font-size:11px;color:#7070a0;margin-top:2px}
        .badge-br{background:rgba(244,166,34,.15);color:#F4A622;border:1px solid rgba(244,166,34,.3);padding:2px 8px;border-radius:50px;font-size:10px;font-weight:700;flex-shrink:0}
        .actions{display:flex;gap:5px}
        .btn-a{padding:5px 12px;border-radius:50px;text-decoration:none;font-size:11px;font-weight:700;transition:all .2s;border:1px solid;cursor:pointer;background:transparent}
        .btn-edit{color:#58a6ff;border-color:rgba(88,166,255,.3)}
        .btn-edit:hover{background:rgba(88,166,255,.15)}
        .btn-del{color:#ff6b6b;border-color:rgba(231,76,60,.3)}
        .btn-del:hover{background:rgba(231,76,60,.15)}
        .empty{text-align:center;padding:40px;color:#7070a0}
        .preview-img{width:60px;height:60px;object-fit:cover;border-radius:10px;margin-bottom:8px;display:block;border:2px solid #2e2e5a}

        /* Modal */
        .confirm-overlay{display:none;position:fixed;inset:0;background:rgba(0,0,0,.8);z-index:999;justify-content:center;align-items:center}
        .confirm-overlay.show{display:flex}
        .confirm-box{background:#1e1e3a;border:1px solid #2e2e5a;border-radius:20px;padding:28px 32px;width:420px;box-shadow:0 20px 60px rgba(0,0,0,.6);animation:popIn .2s ease}
        @keyframes popIn{from{opacity:0;transform:scale(.92)}to{opacity:1;transform:scale(1)}}
        .confirm-icon{font-size:36px;text-align:center;margin-bottom:12px}
        .confirm-title{font-size:16px;font-weight:800;color:#fff;text-align:center;margin-bottom:6px}
        .confirm-msg{font-size:13px;color:#8b949e;text-align:center;margin-bottom:14px;line-height:1.5}
        .cascade-warning{background:rgba(231,76,60,.08);border:1px solid rgba(231,76,60,.25);border-radius:12px;padding:12px 14px;margin-bottom:20px;font-size:12px;color:#ff9999;line-height:1.8;text-align:left}
        .confirm-actions{display:flex;gap:10px}
        .confirm-ok{flex:1;padding:12px;background:#e74c3c;color:#fff;border:none;border-radius:50px;font-size:13px;font-weight:800;cursor:pointer;transition:background .2s}
        .confirm-ok:hover{background:#c0392b}
        .confirm-cancel{flex:1;padding:12px;background:transparent;color:#8b949e;border:1.5px solid #2e2e5a;border-radius:50px;font-size:13px;font-weight:700;cursor:pointer;transition:all .2s}
        .confirm-cancel:hover{border-color:#8b949e;color:#fff}
    </style>
</head>
<body>

<header>
    <div class="header-left">
        <div class="logo-dot">🕵️</div>
        <span class="app-name">Doc<span>Mystère</span></span>
    </div>
    <div class="header-right">
        <span class="badge-admin">Administrateur</span>
        <a href="${pageContext.request.contextPath}/logout" class="btn-logout">Déconnexion</a>
    </div>
</header>

<div class="layout">
    <nav class="sidebar">
        <div class="sidebar-title">Administration</div>
        <a href="${pageContext.request.contextPath}/admin" class="sidebar-link">
            <div class="sidebar-icon icon-ens">👥</div>Personnel
        </a>
        <a href="${pageContext.request.contextPath}/admin/specialites" class="sidebar-link active">
            <div class="sidebar-icon icon-sp">🏥</div>Spécialités
        </a>
        <a href="${pageContext.request.contextPath}/admin/branches" class="sidebar-link">
            <div class="sidebar-icon icon-br">⚕️</div>Branches
        </a>
    </nav>

    <div class="main">
        <div class="form-card">
            <div class="form-card-header">
                <div class="form-card-title">
                    <c:choose>
                        <c:when test="${specialite.id != 0}">✏️ Modifier la spécialité</c:when>
                        <c:otherwise>+ Ajouter une spécialité</c:otherwise>
                    </c:choose>
                </div>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/admin/specialites"
                  enctype="multipart/form-data">
                <c:if test="${specialite.id != 0}">
                    <input type="hidden" name="id" value="${specialite.id}"/>
                    <input type="hidden" name="icone_actuelle" value="${specialite.icone}"/>
                </c:if>
                <div class="form-card-body">
                    <div class="form-group">
                        <label>Nom <span class="required">*</span></label>
                        <input type="text" name="nom" value="${specialite.nom}"
                               placeholder="ex: Gastro-entérologie" required/>
                    </div>
                    <div class="form-group">
                        <label>Branche médicale <span class="required">*</span></label>
                        <select name="brancheId" required>
                            <option value="">-- Choisir --</option>
                            <c:forEach var="b" items="${branches}">
                                <option value="${b.id}"
                                    <c:if test="${specialite.brancheId == b.id}">selected</c:if>>
                                    ${b.nom}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Image de la spécialité</label>
                        <c:if test="${not empty specialite.icone}">
                            <img src="${specialite.icone}" alt="image actuelle" class="preview-img"/>
                        </c:if>
                        <input type="file" name="image" accept="image/*"/>
                    </div>
                    <div class="form-group" style="margin-bottom:0">
                        <label>Description</label>
                        <textarea name="description"
                                  placeholder="Description courte...">${specialite.description}</textarea>
                    </div>
                </div>
                <div class="form-footer">
                    <button type="submit" class="btn-save">
                        <c:choose>
                            <c:when test="${specialite.id != 0}">Enregistrer</c:when>
                            <c:otherwise>Ajouter</c:otherwise>
                        </c:choose>
                    </button>
                    <c:if test="${specialite.id != 0}">
                        <a href="${pageContext.request.contextPath}/admin/specialites" class="btn-cancel">Annuler</a>
                    </c:if>
                </div>
            </form>
        </div>

        <div class="list-section">
            <div class="page-title">Spécialités médicales</div>
            <div class="section-label"><c:out value="${specialites.size()}"/> spécialités</div>
            <c:choose>
                <c:when test="${empty specialites}">
                    <div class="empty">Aucune spécialité.</div>
                </c:when>
                <c:otherwise>
                    <div class="liste">
                        <c:forEach var="sp" items="${specialites}">
                            <div class="item">
                                <div class="item-icon">
                                    <c:choose>
                                        <c:when test="${not empty sp.icone}">
                                            <img src="${sp.icone}" alt="${sp.nom}"/>
                                        </c:when>
                                        <c:otherwise>🏥</c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="item-info">
                                    <div class="item-nom">${sp.nom}</div>
                                    <div class="item-branch">${sp.brancheNom}</div>
                                </div>
                                <span class="badge-br">${sp.brancheNom}</span>
                                <div class="actions">
                                    <a href="${pageContext.request.contextPath}/admin/specialites?action=edit&id=${sp.id}"
                                       class="btn-a btn-edit">✏️ Modifier</a>
                                    <a href="#" class="btn-a btn-del"
                                       onclick="confirmerSuppression('${pageContext.request.contextPath}/admin/specialites?action=delete&id=${sp.id}', '${sp.nom}'); return false;">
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
</div>

<div class="confirm-overlay" id="confirmModal">
    <div class="confirm-box">
        <div class="confirm-icon">⚠️</div>
        <div class="confirm-title" id="confirmTitle">Confirmer la suppression</div>
        <div class="confirm-msg">Cette action est irréversible.</div>
        <div class="cascade-warning">
            <strong style="color:#ff6b6b">⚠️ Suppression en cascade :</strong><br>
            • Toutes les <strong>cartes médicales</strong> de cette spécialité seront supprimées.<br>
            • Tous les <strong>QCM et questions</strong> liés seront supprimés.<br>
            • Tous les <strong>diagnostics différentiels</strong> liés seront supprimés.
        </div>
        <div class="confirm-actions">
            <button class="confirm-ok" id="confirmOk">🗑 Supprimer quand même</button>
            <button class="confirm-cancel" onclick="fermerConfirm()">Annuler</button>
        </div>
    </div>
</div>

<script>
    var _confirmUrl = '';
    function confirmerSuppression(url, nom) {
        _confirmUrl = url;
        document.getElementById('confirmTitle').textContent = 'Supprimer la spécialité : ' + nom;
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