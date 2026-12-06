<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — Gestion Barème</title>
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

        .page-layout{display:flex;gap:24px;align-items:flex-start}
        .page-main{flex:1;min-width:0;max-width:calc(100% - 364px)}

        .aide-side{width:340px;flex-shrink:0;position:sticky;top:20px}
        .aide-box{background:#1a1a35;border-left:4px solid #F4A622;border-radius:0 14px 14px 0;padding:18px 20px}
        .aide-box h3{color:#F4A622;font-size:13px;margin-bottom:12px}
        .aide-box ul{padding-left:16px;color:#9090b0;font-size:12px;line-height:1.9}
        .aide-box ul li{margin-bottom:4px}
        .aide-box ul li strong{color:#fff}
        .aide-box ul ul{margin-top:4px;padding-left:14px}

        .card{background:#1e1e3a;border-radius:18px;border:1px solid #2e2e5a;overflow:hidden;margin-bottom:18px}
        .card-header{background:#252550;padding:14px 20px;border-bottom:1px solid #2e2e5a}
        .card-title{font-size:15px;font-weight:800;color:#fff}
        .card-body{padding:18px 20px}
        .desc{font-size:13px;color:#7070a0;margin-bottom:16px;line-height:1.6}

        .select-wrap select{padding:10px 14px;background:#0d0d1a;border:1.5px solid #2e2e5a;border-radius:10px;color:#fff;font-size:13px;outline:none;transition:border-color .2s;width:280px;cursor:pointer}
        .select-wrap select:focus{border-color:#F4A622}

        .form-row{display:flex;gap:12px;flex-wrap:wrap;align-items:flex-end}
        .form-group{display:flex;flex-direction:column;gap:6px}
        .form-group label{font-size:10px;font-weight:700;color:#7070a0;text-transform:uppercase;letter-spacing:1px}
        .form-group input{padding:10px 13px;background:#0d0d1a;border:1.5px solid #2e2e5a;border-radius:10px;color:#fff;font-size:13px;outline:none;transition:border-color .2s;width:160px}
        .form-group input:focus{border-color:#F4A622}
        .form-group input::placeholder{color:#404060}

        .btn{padding:10px 20px;border:none;border-radius:50px;font-size:13px;font-weight:700;cursor:pointer;transition:all .2s}
        .btn-primary{background:#F4A622;color:#0d0d1a}
        .btn-primary:hover{background:#d4891a}
        .btn-success{background:#2ECC9A;color:#0d0d1a}
        .btn-success:hover{background:#27b589}

        .score-row{display:flex;align-items:flex-end;gap:12px;flex-wrap:wrap}
        .score-row .form-group input{width:130px}

        .section-label{font-size:11px;color:#7070a0;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:14px}
        .bareme-list{display:flex;flex-direction:column;gap:10px}
        .bareme-item{background:#1e1e3a;border-radius:18px;padding:16px 20px;display:flex;align-items:center;gap:14px;border:1px solid #2e2e5a;transition:background .2s;flex-wrap:wrap}
        .bareme-item:hover{background:#252550}
        .badge-bonnes{background:rgba(46,204,154,.15);color:#2ECC9A;padding:4px 12px;border-radius:50px;font-weight:700;font-size:12px;flex-shrink:0}
        .bareme-points{display:flex;gap:18px;flex:1;flex-wrap:wrap}
        .point-block{display:flex;flex-direction:column;gap:2px}
        .point-label{font-size:10px;color:#7070a0;font-weight:700;text-transform:uppercase;letter-spacing:1px}
        .point-value-pos{font-size:15px;font-weight:900;color:#2ECC9A}
        .point-value-neg{font-size:15px;font-weight:900;color:#ff6b6b}
        .bareme-actions{display:flex;gap:5px;flex-shrink:0}
        .btn-a{padding:5px 12px;border-radius:50px;font-size:11px;font-weight:700;transition:all .2s;border:1px solid;cursor:pointer;background:transparent}
        .btn-del{color:#ff6b6b;border-color:rgba(231,76,60,.3)}
        .btn-del:hover{background:rgba(231,76,60,.15)}

        .alert{padding:11px 16px;border-radius:10px;margin-bottom:16px;font-size:13px;font-weight:600}
        .alert-success{background:rgba(46,204,154,.1);color:#2ECC9A;border:1px solid rgba(46,204,154,.3)}
        .alert-error{background:rgba(231,76,60,.1);color:#ff6b6b;border:1px solid rgba(231,76,60,.3)}

        .empty{text-align:center;padding:36px;color:#7070a0;font-size:13px}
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
        <div class="badge-user">
            👨‍⚕️ <span>${personne.prenom} ${personne.nom}</span>
        </div>
        <a href="profil" class="btn-profil">🔑 Mon profil</a>
        <a href="logout" class="btn-logout">Déconnexion</a>
    </div>
</header>

<div class="layout">

    <nav class="sidebar">
        <div class="sidebar-title">Enseignant</div>
        <a href="${pageContext.request.contextPath}/cartes"
           class="sidebar-link <%= isCartes ? "active" : "" %>">
            <div class="sidebar-icon icon-cartes">🩺</div>
            Cartes médicales
        </a>
        <a href="${pageContext.request.contextPath}/gestion-bareme"
           class="sidebar-link <%= isBareme ? "active" : "" %>">
            <div class="sidebar-icon icon-bareme">📊</div>
            Barème QCM
        </a>
    </nav>

    <div class="main">
        <div class="page-title">📊 Gestion du Barème QCM</div>

        <c:if test="${not empty msg}">
            <div class="alert alert-success">✅ ${msg}</div>
        </c:if>
        <c:if test="${not empty erreur}">
            <div class="alert alert-error">❌ ${erreur}</div>
        </c:if>

        <div class="page-layout">

            <!-- CONTENU PRINCIPAL -->
            <div class="page-main">

                <div class="card">
                    <div class="card-header"><div class="card-title">Sélectionner une spécialité</div></div>
                    <div class="card-body">
                        <form method="get" action="${pageContext.request.contextPath}/gestion-bareme">
                            <div class="select-wrap">
                                <select name="specialiteId" onchange="this.form.submit()">
                                    <option value="">-- Choisir une spécialité --</option>
                                    <c:forEach var="sp" items="${specialites}">
                                        <option value="${sp.id}" <c:if test="${sp.id == specialiteId}">selected</c:if>>
                                            ${sp.nom}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                        </form>
                    </div>
                </div>

                <c:if test="${not empty specialiteSelectionnee}">

                    <div class="card">
                        <div class="card-header"><div class="card-title">Score final — ${specialiteSelectionnee.nom}</div></div>
                        <div class="card-body">
                            <p class="desc">Définissez le total sur lequel la note finale du joueur sera calculée pour cette spécialité.</p>
                            <form method="post" action="${pageContext.request.contextPath}/gestion-bareme">
                                <input type="hidden" name="action" value="updateScoreFinal" />
                                <input type="hidden" name="specialiteId" value="${specialiteId}" />
                                <div class="score-row">
                                    <div class="form-group">
                                        <label>Score final (sur combien)</label>
                                        <input type="number" name="scoreFinal" step="0.01" min="1"
                                               value="${specialiteSelectionnee.scoreFinal > 0 ? specialiteSelectionnee.scoreFinal : 20}"
                                               placeholder="ex: 20" required />
                                    </div>
                                    <button type="submit" class="btn btn-success">Enregistrer</button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-header"><div class="card-title">Ajouter ou modifier un barème</div></div>
                        <div class="card-body">
                            <p class="desc">Si un barème existe déjà pour ce nombre de bonnes réponses, il sera automatiquement mis à jour.</p>
                            <form method="post" action="${pageContext.request.contextPath}/gestion-bareme">
                                <input type="hidden" name="action" value="upsert" />
                                <input type="hidden" name="specialiteId" value="${specialiteId}" />
                                <div class="form-row">
                                    <div class="form-group">
                                        <label>Nb bonnes réponses</label>
                                        <input type="number" name="nbBonnesReponses" min="0" placeholder="ex: 2" required />
                                    </div>
                                    <div class="form-group">
                                        <label>Bonne cochée (+)</label>
                                        <input type="number" name="pointsBonneReponse" step="0.01" placeholder="ex: 1.00" required />
                                    </div>
                                    <div class="form-group">
                                        <label>Mauvaise cochée (-)</label>
                                        <input type="number" name="pointsMauvaiseReponse" step="0.01" placeholder="ex: -0.50" required />
                                    </div>
                                    <div class="form-group">
                                        <label>Bonne non cochée (-)</label>
                                        <input type="number" name="pointsBonneNonCochee" step="0.01" placeholder="ex: -0.25" required />
                                    </div>
                                    <button type="submit" class="btn btn-primary">Enregistrer</button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <div class="section-label">
                        Barèmes configurés — ${specialiteSelectionnee.nom}
                        (<c:out value="${baremes.size()}"/> barème(s))
                    </div>

                    <c:choose>
                        <c:when test="${empty baremes}">
                            <div class="empty">Aucun barème configuré pour cette spécialité.</div>
                        </c:when>
                        <c:otherwise>
                            <div class="bareme-list">
                                <c:forEach var="b" items="${baremes}">
                                    <div class="bareme-item">
                                        <span class="badge-bonnes">${b.nbBonnesReponses} bonne(s)</span>
                                        <div class="bareme-points">
                                            <div class="point-block">
                                                <span class="point-label">Bonne cochée</span>
                                                <span class="point-value-pos">+<fmt:formatNumber value="${b.pointsBonneReponse}" pattern="#,##0.00"/></span>
                                            </div>
                                            <div class="point-block">
                                                <span class="point-label">Mauvaise cochée</span>
                                                <span class="point-value-neg"><fmt:formatNumber value="${b.pointsMauvaiseReponse}" pattern="#,##0.00"/></span>
                                            </div>
                                            <div class="point-block">
                                                <span class="point-label">Bonne non cochée</span>
                                                <span class="point-value-neg"><fmt:formatNumber value="${b.pointsBonneNonCochee}" pattern="#,##0.00"/></span>
                                            </div>
                                        </div>
                                        <div class="bareme-actions">
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/gestion-bareme"
                                                  onsubmit="return confirm('Supprimer ce barème ?');"
                                                  style="display:inline;">
                                                <input type="hidden" name="action" value="supprimer" />
                                                <input type="hidden" name="specialiteId" value="${specialiteId}" />
                                                <input type="hidden" name="nbBonnesReponses" value="${b.nbBonnesReponses}" />
                                                <button type="submit" class="btn-a btn-del">🗑 Supprimer</button>
                                            </form>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>

                </c:if>
            </div>

            <!-- AIDE STICKY À DROITE -->
            <div class="aide-side">
                <div class="aide-box">
                    <h3>&#9432; Comment fonctionne le système de barème</h3>
                    <ul>
                        <li>Le barème est défini <strong>par spécialité</strong> et <strong>par nombre de bonnes réponses</strong>.</li>
                        <li>Pour chaque configuration, définissez :
                            <ul>
                                <li><strong>Bonne cochée (+)</strong> : points gagnés quand le joueur coche une bonne réponse.</li>
                                <li><strong>Mauvaise cochée (-)</strong> : points perdus quand le joueur coche une mauvaise réponse.</li>
                                <li><strong>Bonne non cochée (-)</strong> : points perdus quand le joueur oublie une bonne réponse.</li>
                            </ul>
                        </li>
                        <li>Si le joueur ne coche <strong>aucune réponse</strong> → <strong>0 point</strong>.</li>
                        <li>Le <strong>score final</strong> définit le total de notation (ex : sur 20, sur 100).</li>
                        <li>Vous pouvez <strong>modifier ou supprimer</strong> un barème à tout moment.</li>
                        <li><strong>Exemple</strong> : question à 2 bonnes réponses → bonne cochée : +1, mauvaise cochée : -0.5, bonne non cochée : -0.5.</li>
                    </ul>
                </div>
            </div>

        </div>
    </div>
</div>
</body>
</html>