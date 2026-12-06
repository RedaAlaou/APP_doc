<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — Mon profil</title>
    <style>
        *{box-sizing:border-box;margin:0;padding:0}
        body{font-family:'Segoe UI',Arial,sans-serif;background:#0d0d1a;color:#fff;min-height:100vh}
        header{padding:20px 32px;display:flex;justify-content:space-between;align-items:center}
        .header-title{font-size:22px;font-weight:900;color:#F4A622}
        .btn-back{color:#7070a0;text-decoration:none;font-size:13px;padding:8px 18px;border:1px solid #2e2e5a;border-radius:50px;transition:all .2s;font-weight:600}
        .btn-back:hover{border-color:#F4A622;color:#F4A622}
        .container{max-width:560px;margin:0 auto;padding:0 24px 48px}

        /* Info enseignant */
        .info-card{background:#1e1e3a;border-radius:18px;padding:20px 24px;border:1px solid #2e2e5a;margin-bottom:24px;display:flex;align-items:center;gap:16px}
        .avatar{width:56px;height:56px;border-radius:50%;background:rgba(46,204,154,.15);display:flex;align-items:center;justify-content:center;font-size:26px}
        .info-nom{font-size:18px;font-weight:800;color:#fff}
        .info-email{font-size:12px;color:#7070a0;margin-top:4px}
        .info-sp{font-size:11px;color:#2ECC9A;font-weight:700;margin-top:4px}

        /* Formulaire */
        .form-card{background:#1e1e3a;border-radius:24px;border:1px solid #2e2e5a;overflow:hidden}
        .form-card-header{background:#252550;padding:18px 24px;border-bottom:1px solid #2e2e5a}
        .form-card-title{font-size:16px;font-weight:800;color:#fff}
        .form-card-body{padding:24px}
        .form-group{margin-bottom:18px}
        label{display:block;color:#7070a0;font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:8px}
        input[type=password]{width:100%;padding:13px 16px;background:#0d0d1a;border:1.5px solid #2e2e5a;border-radius:12px;color:#fff;font-size:14px;outline:none;transition:border-color .25s}
        input:focus{border-color:#F4A622}
        input::placeholder{color:#404060}
        .form-footer{padding:18px 24px;border-top:1px solid #2e2e5a}
        .btn-save{width:100%;padding:14px;background:#F4A622;color:#0d0d1a;border:none;border-radius:50px;font-size:15px;font-weight:800;cursor:pointer;transition:background .2s}
        .btn-save:hover{background:#d4891a}

        /* Alertes */
        .alert{padding:12px 16px;border-radius:12px;font-size:13px;margin-bottom:20px;text-align:center}
        .alert-erreur{background:rgba(231,76,60,.15);border:1px solid rgba(231,76,60,.4);color:#ff6b6b}
        .alert-succes{background:rgba(46,204,154,.15);border:1px solid rgba(46,204,154,.4);color:#2ECC9A}
    </style>
</head>
<body>
<header>
    <div class="header-title">Mon profil</div>
    <a href="cartes" class="btn-back">← Mes cartes</a>
</header>
<div class="container">

    <!-- Infos de l'enseignant -->
    <div class="info-card">
        <div class="avatar">👨‍⚕️</div>
        <div>
            <div class="info-nom">${personne.prenom} ${personne.nom}</div>
            <div class="info-email">${personne.email}</div>
            <div class="info-sp">${personne.specialite} &nbsp;·&nbsp; ${personne.branche}</div>
        </div>
    </div>

    <!-- Modifier mot de passe -->
    <div class="form-card">
        <div class="form-card-header">
            <div class="form-card-title">🔑 Modifier mon mot de passe</div>
        </div>
        <form method="post" action="profil">

            <div class="form-card-body">

                <% if (request.getAttribute("erreur") != null) { %>
                    <div class="alert alert-erreur">⚠️ <%= request.getAttribute("erreur") %></div>
                <% } %>
                <% if (request.getAttribute("succes") != null) { %>
                    <div class="alert alert-succes">✅ <%= request.getAttribute("succes") %></div>
                <% } %>

                <div class="form-group">
                    <label>Ancien mot de passe *</label>
                    <input type="password" name="ancienMdp" placeholder="Votre mot de passe actuel" required/>
                </div>
                <div class="form-group">
                    <label>Nouveau mot de passe *</label>
                    <input type="password" name="nouveauMdp" placeholder="Nouveau mot de passe" required/>
                </div>
                <div class="form-group" style="margin-bottom:0">
                    <label>Confirmer le nouveau mot de passe *</label>
                    <input type="password" name="confirmMdp" placeholder="Confirmer le nouveau mot de passe" required/>
                </div>

            </div>
            <div class="form-footer">
                <button type="submit" class="btn-save">Changer le mot de passe</button>
            </div>
        </form>
    </div>

</div>
</body>
</html>
