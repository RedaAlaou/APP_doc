<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — Connexion</title>
    <style>
        *{box-sizing:border-box;margin:0;padding:0}
        body{font-family:'Segoe UI',Arial,sans-serif;background:#0d0d1a;display:flex;justify-content:center;align-items:center;min-height:100vh}
        /* Bouton retour top right */
        .btn-retour{position:fixed;top:20px;right:24px;display:inline-flex;align-items:center;gap:8px;background:#F4A622;color:#0d0d1a;text-decoration:none;border-radius:50px;padding:12px 22px;font-size:14px;font-weight:800;box-shadow:0 6px 20px rgba(244,166,34,.35);transition:background .2s,transform .15s,box-shadow .2s;z-index:10}
        .btn-retour:hover{background:#d4891a;transform:translateY(-2px);box-shadow:0 10px 28px rgba(244,166,34,.45)}
        .btn-retour:active{transform:translateY(0)}
        .wrapper{width:420px;padding:20px}
        .logo-area{text-align:center;margin-bottom:36px}
        .logo-badge{width:110px;height:110px;background:#1e1e3a;border-radius:50%;border:3px solid #F4A622;margin:0 auto 18px;display:flex;align-items:center;justify-content:center;font-size:52px;box-shadow:0 0 30px rgba(244,166,34,.2)}
        .logo-title{font-size:30px;font-weight:900;color:#fff}
        .logo-title span{color:#F4A622}
        .logo-sub{color:#7070a0;font-size:13px;margin-top:6px}
        .card{background:#1e1e3a;border-radius:24px;padding:36px 32px;border:1px solid #2e2e5a;box-shadow:0 20px 60px rgba(0,0,0,.5)}
        .card-title{font-size:18px;font-weight:700;color:#fff;margin-bottom:24px;text-align:center}
        .erreur{background:rgba(231,76,60,.15);border:1px solid rgba(231,76,60,.4);color:#ff6b6b;padding:12px 16px;border-radius:12px;font-size:13px;margin-bottom:20px;text-align:center}
        .form-group{margin-bottom:18px}
        label{display:block;color:#7070a0;font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:8px}
        input[type=email],input[type=password]{width:100%;padding:14px 18px;background:#0d0d1a;border:1.5px solid #2e2e5a;border-radius:14px;color:#fff;font-size:15px;outline:none;transition:border-color .25s}
        input:focus{border-color:#F4A622}
        input::placeholder{color:#404060}
        .btn-primary{display:block;width:100%;padding:16px;background:#F4A622;color:#0d0d1a;border:none;border-radius:50px;font-size:16px;font-weight:800;cursor:pointer;margin-top:28px;transition:background .2s}
        .btn-primary:hover{background:#d4891a}
    </style>
</head>
<body>
<!-- Bouton retour fixe en haut à droite -->
<a href="index.jsp" class="btn-retour">← Retour à l'accueil</a>

<div class="wrapper">
    <div class="logo-area">
        <div class="logo-badge">🕵️</div>
        <div class="logo-title">Doc<span>Mystère</span></div>
        <div class="logo-sub">Back-office</div>
    </div>
    <div class="card">
        <div class="card-title">Connexion</div>
        <% if (request.getAttribute("erreur") != null) { %>
            <div class="erreur">⚠️ <%= request.getAttribute("erreur") %></div>
        <% } %>
        <form method="post" action="login">
            <div class="form-group">
                <label>Email académique</label>
                <input type="email" name="email" placeholder="prenom.nom@univ.ma" required autofocus/>
            </div>
            <div class="form-group">
                <label>Mot de passe</label>
                <input type="password" name="password" placeholder="••••••••" required/>
            </div>
            <button type="submit" class="btn-primary">Se connecter</button>
        </form>
    </div>
</div>
</body>
</html>
