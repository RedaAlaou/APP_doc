<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — Différentiels</title>
    <style>
        *{box-sizing:border-box;margin:0;padding:0}
        body{font-family:'Segoe UI',Arial,sans-serif;background:#0d0d1a;color:#fff;min-height:100vh}
        header{padding:20px 32px;display:flex;justify-content:space-between;align-items:center}
        .header-title{font-size:24px;font-weight:900;color:#2ECC9A}
        .btn-back{color:#7070a0;text-decoration:none;font-size:13px;padding:8px 18px;border:1px solid #2e2e5a;border-radius:50px;transition:all .2s;font-weight:600}
        .btn-back:hover{border-color:#2ECC9A;color:#2ECC9A}
        .container{max-width:720px;margin:0 auto;padding:0 24px 48px}
        .info-card{background:#1e1e3a;border-radius:18px;padding:20px 24px;border:1px solid #2e2e5a;margin-bottom:24px;display:flex;align-items:center;gap:16px}
        .info-card-icon{width:50px;height:50px;background:rgba(46,204,154,.15);border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:24px;flex-shrink:0}
        .info-carte-nom{font-size:18px;font-weight:800;color:#fff}
        .info-carte-sp{font-size:12px;color:#2ECC9A;margin-top:4px;font-weight:600}
        .form-card{background:#1e1e3a;border-radius:24px;border:1px solid #2e2e5a;overflow:hidden}
        .form-card-header{background:#252550;padding:18px 24px;border-bottom:1px solid #2e2e5a}
        .form-card-title{font-size:16px;font-weight:800;color:#fff}
        .form-card-sub{font-size:12px;color:#7070a0;margin-top:4px}
        .form-card-body{padding:20px 24px}
        .carte-check{display:flex;align-items:center;gap:14px;padding:14px 16px;border-radius:14px;border:1.5px solid #2e2e5a;margin-bottom:10px;cursor:pointer;transition:all .2s;background:#0d0d1a}
        .carte-check:hover{border-color:#2ECC9A;background:#0d1a14}
        .carte-check.selected{border-color:#2ECC9A;background:rgba(46,204,154,.08)}
        .carte-check input[type=checkbox]{display:none}
        .check-box{width:22px;height:22px;border:2px solid #2e2e5a;border-radius:6px;display:flex;align-items:center;justify-content:center;flex-shrink:0;transition:all .2s;font-size:13px}
        .carte-check.selected .check-box{background:#2ECC9A;border-color:#2ECC9A;color:#0d0d1a}
        .check-info{flex:1}
        .check-nom{font-size:14px;font-weight:700;color:#fff}
        .check-sp{font-size:11px;color:#7070a0;margin-top:2px}
        .form-footer{padding:20px 24px;border-top:1px solid #2e2e5a;display:flex;gap:12px}
        .btn-save{flex:1;padding:14px;background:#2ECC9A;color:#0d0d1a;border:none;border-radius:50px;font-size:15px;font-weight:800;cursor:pointer;transition:background .2s}
        .btn-save:hover{background:#27b589}
        .btn-cancel{padding:14px 28px;background:transparent;color:#7070a0;border:1.5px solid #2e2e5a;border-radius:50px;text-decoration:none;font-size:15px;font-weight:700;transition:all .2s}
        .btn-cancel:hover{border-color:#7070a0;color:#fff}
        .empty{text-align:center;padding:40px;color:#7070a0;font-size:14px}
    </style>
    <script>
        function toggleCheck(el) {
            el.classList.toggle('selected');
            el.querySelector('input').checked = el.classList.contains('selected');
            el.querySelector('.check-box').textContent = el.classList.contains('selected') ? '✓' : '';
        }
    </script>
</head>
<body>
<header>
    <div class="header-title">🔗 Différentiels</div>
    <a href="cartes" class="btn-back">← Retour</a>
</header>
<div class="container">

    <!-- Carte principale -->
    <div class="info-card">
        <div class="info-card-icon">🩺</div>
        <div>
            <div class="info-carte-nom">${carte.nom}</div>
            <div class="info-carte-sp">${carte.specialiteNom}</div>
        </div>
    </div>

    <div class="form-card">
        <div class="form-card-header">
            <div class="form-card-title">Choisir les diagnostics différentiels</div>
            <div class="form-card-sub">Cochez les pathologies qui peuvent être confondues avec <strong>${carte.nom}</strong></div>
        </div>

        <form method="post" action="differentiels">
            <input type="hidden" name="carteId" value="${carte.id}"/>

            <div class="form-card-body">
                <c:choose>
                    <c:when test="${empty toutesCartes}">
                        <div class="empty">Aucune autre carte disponible.</div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="c" items="${toutesCartes}">
                            <c:if test="${c.id != carte.id}">
                                <c:set var="estDiff" value="false"/>
                                <c:forEach var="diffId" items="${differentielIds}">
                                    <c:if test="${diffId == c.id}"><c:set var="estDiff" value="true"/></c:if>
                                </c:forEach>
                                <div class="carte-check ${estDiff ? 'selected' : ''}"
                                     onclick="toggleCheck(this)">
                                    <input type="checkbox" name="differentielIds"
                                           value="${c.id}" ${estDiff ? 'checked' : ''}/>
                                    <div class="check-box">${estDiff ? '✓' : ''}</div>
                                    <div class="check-info">
                                        <div class="check-nom">${c.nom}</div>
                                        <div class="check-sp">${c.specialiteNom}</div>
                                    </div>
                                </div>
                            </c:if>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="form-footer">
                <button type="submit" class="btn-save">Enregistrer les différentiels</button>
                <a href="cartes" class="btn-cancel">Annuler</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>
