<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Invalider toute session existante quand on revient à l'accueil
    HttpSession s = request.getSession(false);
    if (s != null) s.invalidate();
    // Anti-cache
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DocMystère — Back-office</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; }

        body {
            font-family: 'Segoe UI', Arial, sans-serif;
            background: #0d0d1a;
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            padding: 40px 20px;
            /* PAS de overflow:hidden pour que le bouton soit visible */
        }

        /* Cercles décoratifs */
        .bg-circle {
            position: fixed;
            border-radius: 50%;
            opacity: 0.06;
            background: #F4A622;
            pointer-events: none;
            z-index: 0;
        }
        .bg-circle-1 { width: 500px; height: 500px; top: -200px; right: -150px; }
        .bg-circle-2 { width: 350px; height: 350px; bottom: -100px; left: -100px; }

        .wrapper {
            text-align: center;
            z-index: 1;
            width: 100%;
            max-width: 520px;
        }

        /* Logo */
        .logo-img {
            width: 150px; height: 150px;
            border-radius: 50%;
            border: 4px solid #F4A622;
            box-shadow: 0 0 40px rgba(244,166,34,.3);
            object-fit: cover;
            background: #ffffff;
            margin-bottom: 20px;
            animation: fadeInDown .7s ease;
        }

        #logo-fallback {
            display: none;
            width: 150px; height: 150px;
            border-radius: 50%;
            border: 4px solid #F4A622;
            background: #1e1e3a;
            margin: 0 auto 20px;
            align-items: center;
            justify-content: center;
            font-size: 64px;
            box-shadow: 0 0 40px rgba(244,166,34,.3);
            animation: fadeInDown .7s ease;
        }

        .title {
            font-size: 38px; font-weight: 900;
            color: #ffffff; letter-spacing: -1px;
            margin-bottom: 8px;
            animation: fadeInUp .7s ease .1s both;
        }
        .title span { color: #F4A622; }

        .subtitle {
            font-size: 15px; color: #7070a0;
            margin-bottom: 12px;
            animation: fadeInUp .7s ease .2s both;
        }

        .divider {
            width: 60px; height: 3px;
            background: #F4A622; border-radius: 2px;
            margin: 16px auto 28px;
            animation: fadeInUp .7s ease .25s both;
        }

        /* Card bienvenue */
        .welcome-card {
            background: #1e1e3a;
            border: 1px solid #2e2e5a;
            border-radius: 20px;
            padding: 24px 32px;
            margin-bottom: 28px;
            animation: fadeInUp .7s ease .3s both;
        }
        .welcome-icon { font-size: 30px; margin-bottom: 10px; }
        .welcome-title { font-size: 18px; font-weight: 800; color: #fff; margin-bottom: 10px; }
        .welcome-text { font-size: 14px; color: #B0B0C0; line-height: 1.7; }
        .welcome-text strong { color: #F4A622; }

        /* ======= BOUTON PRINCIPAL ======= */
        .btn-acceder {
            display: inline-block;
            padding: 16px 52px;
            background: #F4A622;
            color: #0d0d1a;
            text-decoration: none;
            border-radius: 50px;
            font-size: 17px;
            font-weight: 800;
            letter-spacing: 0.3px;
            box-shadow: 0 8px 24px rgba(244,166,34,.35);
            transition: background .2s, transform .15s, box-shadow .2s;
            animation: fadeInUp .7s ease .4s both;
            /* S'assurer que le bouton est bien visible */
            position: relative;
            z-index: 2;
        }
        .btn-acceder:hover {
            background: #d4891a;
            transform: translateY(-3px);
            box-shadow: 0 14px 32px rgba(244,166,34,.45);
        }
        .btn-acceder:active { transform: translateY(0); }

        .footer {
            margin-top: 32px;
            font-size: 11px; color: #404060;
            animation: fadeInUp .7s ease .5s both;
        }

        @keyframes fadeInDown {
            from { opacity: 0; transform: translateY(-30px); }
            to   { opacity: 1; transform: translateY(0); }
        }
        @keyframes fadeInUp {
            from { opacity: 0; transform: translateY(20px); }
            to   { opacity: 1; transform: translateY(0); }
        }
    </style>
</head>
<body>

    <div class="bg-circle bg-circle-1"></div>
    <div class="bg-circle bg-circle-2"></div>

    <div class="wrapper">

        <!-- Logo avec fallback -->
        <img src="images/logo.png"
             alt="Logo DocMystère"
             class="logo-img"
             onerror="this.style.display='none';
                      document.getElementById('logo-fallback').style.display='flex'"/>
        <div id="logo-fallback">🕵️</div>

        <!-- Titre -->
        <div class="title">Doc<span>Mystère</span></div>
        <div class="subtitle">Plateforme d'apprentissage médical gamifiée</div>
        <div class="divider"></div>

       <!-- Card bienvenue -->
<div class="welcome-card">
    <div class="welcome-icon">👨‍⚕️</div>
    <div class="welcome-title">Bienvenue dans le Back-office</div>
    <div class="welcome-text">
        Gérez l'ensemble des <strong>contenus médicaux</strong> de l'application DocMystère :
        branches, spécialités, cartes pathologies, diagnostics différentiels et questions QCM.<br><br>
        Connectez-vous pour accéder à votre espace selon votre rôle 
        <strong>administrateur</strong> ou <strong>enseignant</strong>.
    </div>
</div>

        <!-- BOUTON CONNEXION -->
        <a href="login" class="btn-acceder">
            🔐 &nbsp; Accéder au back-office
        </a>

        <div class="footer">
            DocMystère — Back-office v1.0
        </div>

    </div>

</body>
</html>
