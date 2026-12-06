<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — Personnel</title>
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
        .main{flex:1;padding:24px;overflow-y:auto}
        .page-title{font-size:22px;font-weight:900;color:#F4A622;margin-bottom:18px}
        .btn-add{display:inline-flex;align-items:center;gap:6px;background:#2ECC9A;color:#0d0d1a;padding:10px 20px;border-radius:50px;text-decoration:none;font-size:13px;font-weight:800;transition:background .2s;margin-bottom:18px}
        .btn-add:hover{background:#27b589}
        .section-label{font-size:10px;color:#7070a0;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:12px}
        .liste{display:flex;flex-direction:column;gap:8px}
        .item{background:#1e1e3a;border-radius:16px;padding:14px 18px;display:flex;align-items:center;gap:12px;border:1px solid #2e2e5a;transition:background .2s}
        .item:hover{background:#252550}
        .avatar{width:42px;height:42px;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:18px;flex-shrink:0}
        .avatar-admin{background:rgba(244,166,34,.15)}
        .avatar-enseignant{background:rgba(46,204,154,.15)}
        .info{flex:1}
        .nom{font-size:15px;font-weight:700;color:#fff}
        .detail{font-size:11px;color:#7070a0;margin-top:2px}
        .badge-role-admin{background:rgba(244,166,34,.15);color:#F4A622;border:1px solid rgba(244,166,34,.3);padding:3px 10px;border-radius:50px;font-size:10px;font-weight:700;flex-shrink:0}
        .badge-role-enseignant{background:rgba(46,204,154,.15);color:#2ECC9A;border:1px solid rgba(46,204,154,.3);padding:3px 10px;border-radius:50px;font-size:10px;font-weight:700;flex-shrink:0}
        .actions{display:flex;gap:5px;flex-shrink:0}
        .btn-a{padding:5px 12px;border-radius:50px;text-decoration:none;font-size:11px;font-weight:700;transition:all .2s;border:1px solid;cursor:pointer;background:transparent}
        .btn-edit{color:#58a6ff;border-color:rgba(88,166,255,.3)}
        .btn-edit:hover{background:rgba(88,166,255,.15)}
        .btn-mdp{color:#F4A622;border-color:rgba(244,166,34,.3)}
        .btn-mdp:hover{background:rgba(244,166,34,.15)}
        .btn-del{color:#ff6b6b;border-color:rgba(231,76,60,.3)}
        .btn-del:hover{background:rgba(231,76,60,.15)}
        .empty{text-align:center;padding:60px;color:#7070a0}
        .filtres{display:flex;gap:8px;margin-bottom:16px;flex-wrap:wrap}
        .filtre-btn{padding:6px 16px;border-radius:50px;font-size:12px;font-weight:700;cursor:pointer;border:1px solid #2e2e5a;background:transparent;color:#7070a0;transition:all .2s}
        .filtre-btn:hover{border-color:#F4A622;color:#F4A622}
        .filtre-btn.actif{background:rgba(244,166,34,.12);color:#F4A622;border-color:rgba(244,166,34,.3)}

        /* Modal reset mdp */
        .modal-overlay{display:none;position:fixed;inset:0;background:rgba(0,0,0,.7);z-index:100;justify-content:center;align-items:center}
        .modal-overlay.show{display:flex}
        .modal{background:#1e1e3a;border-radius:20px;padding:26px;width:380px;border:1px solid #2e2e5a}
        .modal-title{font-size:15px;font-weight:800;color:#fff;margin-bottom:18px}
        .modal input{width:100%;padding:11px 14px;background:#0d0d1a;border:1.5px solid #2e2e5a;border-radius:10px;color:#fff;font-size:14px;outline:none;margin-bottom:14px}
        .modal input:focus{border-color:#F4A622}
        .modal-actions{display:flex;gap:10px}
        .btn-confirm{flex:1;padding:11px;background:#F4A622;color:#0d0d1a;border:none;border-radius:50px;font-size:13px;font-weight:800;cursor:pointer}
        .btn-close-modal{padding:11px 18px;background:transparent;color:#7070a0;border:1.5px solid #2e2e5a;border-radius:50px;font-size:13px;cursor:pointer}

        /* Modal suppression enseignant */
        .confirm-overlay{display:none;position:fixed;inset:0;background:rgba(0,0,0,.8);z-index:999;justify-content:center;align-items:center}
        .confirm-overlay.show{display:flex}
        .confirm-box{background:#1e1e3a;border:1px solid #2e2e5a;border-radius:24px;padding:28px 32px;width:420px;box-shadow:0 20px 60px rgba(0,0,0,.6);animation:popIn .2s ease}
        @keyframes popIn{from{opacity:0;transform:scale(.92)}to{opacity:1;transform:scale(1)}}
        .confirm-icon{font-size:40px;text-align:center;margin-bottom:12px}
        .confirm-title{font-size:17px;font-weight:800;color:#fff;text-align:center;margin-bottom:6px}
        .confirm-msg{font-size:13px;color:#8b949e;text-align:center;margin-bottom:8px;line-height:1.5}
        .confirm-nom{font-size:14px;color:#F4A622;font-weight:700;text-align:center;margin-bottom:20px}
        .confirm-question{font-size:13px;color:#fff;font-weight:700;text-align:center;margin-bottom:16px}
        .confirm-options{display:flex;flex-direction:column;gap:10px;margin-bottom:16px}
        .confirm-opt{padding:14px 18px;border-radius:14px;border:1.5px solid #2e2e5a;cursor:pointer;transition:all .2s;text-align:left}
        .confirm-opt:hover{border-color:#F4A622;background:rgba(244,166,34,.05)}
        .confirm-opt-title{font-size:13px;font-weight:700;color:#fff;margin-bottom:3px}
        .confirm-opt-desc{font-size:11px;color:#7070a0}
        .confirm-opt.danger:hover{border-color:#ff6b6b;background:rgba(231,76,60,.06)}
        .confirm-opt.danger .confirm-opt-title{color:#ff6b6b}
        .confirm-cancel-btn{width:100%;padding:11px;background:transparent;color:#7070a0;border:1.5px solid #2e2e5a;border-radius:50px;font-size:13px;font-weight:700;cursor:pointer;transition:all .2s}
        .confirm-cancel-btn:hover{border-color:#8b949e;color:#fff}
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
        <a href="${pageContext.request.contextPath}/admin" class="sidebar-link active">
            <div class="sidebar-icon icon-ens">👥</div>Personnel
        </a>
        <a href="${pageContext.request.contextPath}/admin/specialites" class="sidebar-link">
            <div class="sidebar-icon icon-sp">🏥</div>Spécialités
        </a>
        <a href="${pageContext.request.contextPath}/admin/branches" class="sidebar-link">
            <div class="sidebar-icon icon-br">⚕️</div>Branches
        </a>
    </nav>

    <div class="main">
        <div class="page-title">Gestion du personnel</div>
        <a href="${pageContext.request.contextPath}/admin?action=new" class="btn-add">
            + Ajouter un membre du personnel
        </a>

        <div class="filtres">
            <button class="filtre-btn actif" onclick="filtrer('tous', this)">Tous</button>
            <button class="filtre-btn" onclick="filtrer('admin', this)">Administrateurs</button>
            <button class="filtre-btn" onclick="filtrer('enseignant', this)">Enseignants</button>
        </div>

        <div class="section-label">
            Personnel (<c:out value="${enseignants.size()}"/>)
        </div>

        <c:choose>
            <c:when test="${empty enseignants}">
                <div class="empty">Aucun membre du personnel.</div>
            </c:when>
            <c:otherwise>
                <div class="liste" id="listPersonnel">
                    <c:forEach var="e" items="${enseignants}">
                        <div class="item" data-role="${e.role}">
                            <div class="avatar ${e.role == 'admin' ? 'avatar-admin' : 'avatar-enseignant'}">
                                ${e.role == 'admin' ? '🛡️' : '👨‍⚕️'}
                            </div>
                            <div class="info">
                                <div class="nom">${e.prenom} ${e.nom}</div>
                                <div class="detail">${e.email}</div>
                            </div>
                            <span class="${e.role == 'admin' ? 'badge-role-admin' : 'badge-role-enseignant'}">
                                ${e.role == 'admin' ? 'Administrateur' : 'Enseignant'}
                            </span>
                            <div class="actions">
                                <a href="${pageContext.request.contextPath}/admin?action=edit&id=${e.id}"
                                   class="btn-a btn-edit">✏️ Modifier</a>
                                <button class="btn-a btn-mdp"
                                        onclick="ouvrirModalMdp(${e.id}, '${e.prenom} ${e.nom}')">
                                    🔑 Mot de passe
                                </button>
                                <button class="btn-a btn-del"
                                        onclick="confirmerSuppressionPersonnel(
                                            ${e.id},
                                            '${e.prenom} ${e.nom}',
                                            '${e.role}')">
                                    🗑 Supprimer
                                </button>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<!-- Modal reset mot de passe -->
<div class="modal-overlay" id="modal">
    <div class="modal">
        <div class="modal-title">🔑 Réinitialiser le mot de passe de <span id="modal-nom"></span></div>
        <form method="get" action="${pageContext.request.contextPath}/admin">
            <input type="hidden" name="action" value="resetPassword"/>
            <input type="hidden" name="id" id="modal-id"/>
            <input type="text" name="nouveau" placeholder="Nouveau mot de passe" required/>
            <div class="modal-actions">
                <button type="submit" class="btn-confirm">Confirmer</button>
                <button type="button" class="btn-close-modal" onclick="fermerModal()">Annuler</button>
            </div>
        </form>
    </div>
</div>

<!-- Modal suppression personnel -->
<div class="confirm-overlay" id="confirmModal">
    <div class="confirm-box">
        <div class="confirm-icon">🗑️</div>
        <div class="confirm-title">Supprimer un membre du personnel</div>
        <div class="confirm-msg">Vous êtes sur le point de supprimer :</div>
        <div class="confirm-nom" id="confirmNom"></div>

        <!-- Options pour enseignant -->
        <div id="optionsEnseignant">
            <div class="confirm-question">Que faire avec les cartes médicales de cet enseignant ?</div>
            <div class="confirm-options">
                <div class="confirm-opt" onclick="executerSuppression(false)">
                    <div class="confirm-opt-title">✅ Conserver les cartes médicales</div>
                    <div class="confirm-opt-desc">
                        L'enseignant est supprimé mais ses cartes, QCM et différentiels restent dans le système.
                    </div>
                </div>
                <div class="confirm-opt danger" onclick="executerSuppression(true)">
                    <div class="confirm-opt-title">🗑 Supprimer avec toutes ses cartes</div>
                    <div class="confirm-opt-desc">
                        L'enseignant et toutes ses cartes médicales, questions QCM et différentiels seront supprimés.
                    </div>
                </div>
            </div>
        </div>

        <!-- Confirmation simple pour admin -->
        <div id="optionsAdmin" style="display:none">
            <div class="confirm-question">Confirmer la suppression de cet administrateur ?</div>
            <div class="confirm-options">
                <div class="confirm-opt danger" onclick="executerSuppression(false)">
                    <div class="confirm-opt-title">🗑 Confirmer la suppression</div>
                    <div class="confirm-opt-desc">Cet administrateur sera définitivement supprimé.</div>
                </div>
            </div>
        </div>

        <button class="confirm-cancel-btn" onclick="fermerConfirm()">Annuler</button>
    </div>
</div>

<script>
    var _deleteId   = null;
    var _deleteRole = null;
    var _deleteUrl  = '${pageContext.request.contextPath}/admin';

    function ouvrirModalMdp(id, nom) {
        document.getElementById('modal-nom').textContent = nom;
        document.getElementById('modal-id').value = id;
        document.getElementById('modal').classList.add('show');
    }
    function fermerModal() {
        document.getElementById('modal').classList.remove('show');
    }

    function confirmerSuppressionPersonnel(id, nom, role) {
        _deleteId   = id;
        _deleteRole = role;
        document.getElementById('confirmNom').textContent = nom;

        // Afficher les bonnes options selon le rôle
        if (role === 'enseignant') {
            document.getElementById('optionsEnseignant').style.display = 'block';
            document.getElementById('optionsAdmin').style.display      = 'none';
        } else {
            document.getElementById('optionsEnseignant').style.display = 'none';
            document.getElementById('optionsAdmin').style.display      = 'block';
        }

        document.getElementById('confirmModal').classList.add('show');
    }

    function executerSuppression(avecCartes) {
        var url = _deleteUrl
            + '?action=delete&id=' + _deleteId
            + '&avecCartes=' + avecCartes;
        window.location.href = url;
    }

    function fermerConfirm() {
        document.getElementById('confirmModal').classList.remove('show');
    }

    function filtrer(role, btn) {
        document.querySelectorAll('.filtre-btn').forEach(function(b) { b.classList.remove('actif'); });
        btn.classList.add('actif');
        document.querySelectorAll('.item').forEach(function(item) {
            item.style.display = (role === 'tous' || item.dataset.role === role) ? 'flex' : 'none';
        });
    }
</script>
</body>
</html>