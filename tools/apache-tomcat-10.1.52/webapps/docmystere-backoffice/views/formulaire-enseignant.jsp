<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>DocMystère — <c:choose><c:when test="${enseignant.id != 0}">Modifier</c:when><c:otherwise>Ajouter</c:otherwise></c:choose> un membre du personnel</title>
    <style>
        *{box-sizing:border-box;margin:0;padding:0}
        body{font-family:'Segoe UI',Arial,sans-serif;background:#0d0d1a;color:#fff;min-height:100vh}
        header{padding:20px 32px;display:flex;justify-content:space-between;align-items:center}
        .header-title{font-size:22px;font-weight:900;color:#F4A622}
        .btn-back{color:#7070a0;text-decoration:none;font-size:13px;padding:8px 18px;border:1px solid #2e2e5a;border-radius:50px;transition:all .2s;font-weight:600}
        .btn-back:hover{border-color:#F4A622;color:#F4A622}
        .container{max-width:680px;margin:0 auto;padding:0 24px 48px}
        .form-card{background:#1e1e3a;border-radius:24px;border:1px solid #2e2e5a;overflow:hidden}
        .form-card-header{background:#252550;padding:20px 28px;border-bottom:1px solid #2e2e5a;display:flex;align-items:center;gap:12px}
        .form-icon{width:42px;height:42px;background:rgba(244,166,34,.15);border-radius:12px;display:flex;align-items:center;justify-content:center;font-size:20px}
        .form-card-title{font-size:17px;font-weight:800;color:#fff}
        .form-card-body{padding:26px}
        .form-row{display:grid;grid-template-columns:1fr 1fr;gap:16px}
        .form-group{margin-bottom:18px}
        label{display:block;color:#7070a0;font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:1px;margin-bottom:8px}
        .required{color:#F4A622}
        input[type=text],input[type=email],input[type=password],input[type=tel],select{width:100%;padding:12px 14px;background:#0d0d1a;border:1.5px solid #2e2e5a;border-radius:12px;color:#fff;font-size:14px;font-family:'Segoe UI',Arial,sans-serif;outline:none;transition:border-color .25s}
        input:focus,select:focus{border-color:#F4A622}
        input::placeholder{color:#404060}
        select option{background:#1e1e3a}

        /* Sélecteur de rôle */
        .role-selector{display:flex;gap:12px;margin-bottom:4px}
        .role-option{flex:1;padding:14px;border-radius:12px;border:1.5px solid #2e2e5a;cursor:pointer;text-align:center;transition:all .2s;background:#0d0d1a}
        .role-option:hover{border-color:#F4A622}
        .role-option.selected-admin{border-color:#F4A622;background:rgba(244,166,34,.08)}
        .role-option.selected-enseignant{border-color:#2ECC9A;background:rgba(46,204,154,.08)}
        .role-option-icon{font-size:24px;margin-bottom:6px}
        .role-option-label{font-size:13px;font-weight:700;color:#fff}
        .role-option-desc{font-size:11px;color:#7070a0;margin-top:3px}

        .divider{display:flex;align-items:center;gap:10px;margin:4px 0 18px}
        .divider-label{font-size:11px;font-weight:700;color:#7070a0;text-transform:uppercase;letter-spacing:1px;white-space:nowrap}
        .divider-line{flex:1;height:1px;background:#2e2e5a}
        .mdp-hint{font-size:11px;color:#7070a0;margin-top:5px;font-style:italic}

        .section-enseignant{transition:opacity .2s}
        .section-enseignant.masque{opacity:0.3;pointer-events:none}

        .form-footer{padding:18px 26px;border-top:1px solid #2e2e5a;display:flex;gap:10px}
        .btn-save{flex:1;padding:14px;background:#F4A622;color:#0d0d1a;border:none;border-radius:50px;font-size:15px;font-weight:800;cursor:pointer;transition:background .2s}
        .btn-save:hover{background:#d4891a}
        .btn-cancel{padding:14px 24px;background:transparent;color:#7070a0;border:1.5px solid #2e2e5a;border-radius:50px;text-decoration:none;font-size:15px;font-weight:700;transition:all .2s}
        .btn-cancel:hover{border-color:#7070a0;color:#fff}
    </style>
</head>
<body>

<header>
    <div class="header-title">
        <c:choose>
            <c:when test="${enseignant.id != 0}">Modifier le membre du personnel</c:when>
            <c:otherwise>Ajouter un membre du personnel</c:otherwise>
        </c:choose>
    </div>
    <a href="admin" class="btn-back">← Retour</a>
</header>

<div class="container">
    <div class="form-card">
        <div class="form-card-header">
            <div class="form-icon">👥</div>
            <div class="form-card-title">
                <c:choose>
                    <c:when test="${enseignant.id != 0}">${enseignant.prenom} ${enseignant.nom}</c:when>
                    <c:otherwise>Informations du membre du personnel</c:otherwise>
                </c:choose>
            </div>
        </div>

        <form method="post" action="${pageContext.request.contextPath}/admin">
            <c:if test="${enseignant.id != 0}">
                <input type="hidden" name="id" value="${enseignant.id}"/>
            </c:if>

            <div class="form-card-body">

                <!-- Sélection du rôle -->
                <div class="form-group">
                    <label>Rôle <span class="required">*</span></label>
                    <input type="hidden" name="role" id="roleInput"
                           value="${not empty enseignant.role ? enseignant.role : 'enseignant'}"/>
                    <div class="role-selector">
                        <div class="role-option" id="optionEnseignant" onclick="selectionnerRole('enseignant')">
                            <div class="role-option-icon">👨‍⚕️</div>
                            <div class="role-option-label">Enseignant</div>
                            <div class="role-option-desc">Gère les cartes et QCM</div>
                        </div>
                        <div class="role-option" id="optionAdmin" onclick="selectionnerRole('admin')">
                            <div class="role-option-icon">🛡️</div>
                            <div class="role-option-label">Administrateur</div>
                            <div class="role-option-desc">Gère branches, spécialités et personnel</div>
                        </div>
                    </div>
                </div>

                <div class="divider">
                    <span class="divider-label">Informations personnelles</span>
                    <div class="divider-line"></div>
                </div>

                <!-- Nom + Prénom -->
                <div class="form-row">
                    <div class="form-group">
                        <label>Nom <span class="required">*</span></label>
                        <input type="text" name="nom" value="${enseignant.nom}" placeholder="Nom" required/>
                    </div>
                    <div class="form-group">
                        <label>Prénom <span class="required">*</span></label>
                        <input type="text" name="prenom" value="${enseignant.prenom}" placeholder="Prénom" required/>
                    </div>
                </div>

                <!-- Email -->
                <div class="form-group">
                    <label>Email <span class="required">*</span></label>
                    <input type="email" name="email" value="${enseignant.email}"
                           placeholder="prenom.nom@univ.ma" required/>
                </div>

                <!-- Section spécifique enseignant -->
                <div class="section-enseignant" id="sectionEnseignant">
                    <div class="divider">
                        <span class="divider-label">Spécialité médicale</span>
                        <div class="divider-line"></div>
                    </div>

                    <!-- Branche + Spécialité filtrée -->
                    <div class="form-row">
                        <div class="form-group">
                            <label>Branche médicale</label>
                            <select id="selectBranche" onchange="filtrerSpecialites()">
                                <option value="">-- Choisir une branche --</option>
                                <c:forEach var="br" items="${branches}">
                                    <option value="${br.id}">${br.nom}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Spécialité</label>
                            <select name="specialite" id="selectSpecialite">
                                <option value="">-- Choisir d'abord une branche --</option>
                                <c:forEach var="sp" items="${specialites}">
                                    <option value="${sp.nom}"
                                            data-branche="${sp.brancheId}"
                                            <c:if test="${enseignant.specialite == sp.nom}">selected</c:if>>
                                        ${sp.nom}
                                    </option>
                                </c:forEach>
                            </select>
                            <%-- Champ caché pour la branche --%>
                            <input type="hidden" name="branche" id="brancheInput"
                                   value="${enseignant.branche}"/>
                        </div>
                    </div>
                </div>

                <div class="divider">
                    <span class="divider-label">Sécurité</span>
                    <div class="divider-line"></div>
                </div>

                <div class="form-group">
                    <label>
                        Mot de passe
                        <c:if test="${enseignant.id == 0}"><span class="required">*</span></c:if>
                    </label>
                    <input type="password" name="motDePasse"
                           placeholder="${enseignant.id != 0 ? 'Laisser vide pour ne pas changer' : 'Mot de passe initial'}"
                           <c:if test="${enseignant.id == 0}">required</c:if>/>
                    <c:if test="${enseignant.id != 0}">
                        <div class="mdp-hint">Laissez vide pour conserver le mot de passe actuel.</div>
                    </c:if>
                </div>

            </div>

            <div class="form-footer">
                <button type="submit" class="btn-save">
                    <c:choose>
                        <c:when test="${enseignant.id != 0}">Enregistrer</c:when>
                        <c:otherwise>Ajouter le membre du personnel</c:otherwise>
                    </c:choose>
                </button>
                <a href="admin" class="btn-cancel">Annuler</a>
            </div>
        </form>
    </div>
</div>

<script>
    // Stocker toutes les spécialités avec leur branche
    var toutesSpecialites = [];
    document.querySelectorAll('#selectSpecialite option[data-branche]').forEach(function(opt) {
        toutesSpecialites.push({
            value:   opt.value,
            label:   opt.textContent.trim(),
            branche: opt.getAttribute('data-branche'),
            selected: opt.hasAttribute('selected')
        });
    });

    // Initialisation au chargement
    window.addEventListener('DOMContentLoaded', function() {
        // Rôle
        var roleActuel = '${not empty enseignant.role ? enseignant.role : "enseignant"}';
        selectionnerRole(roleActuel);

        // Pré-sélectionner la branche en mode édition
        var selectSp = document.getElementById('selectSpecialite');
        var selectedOpt = selectSp.querySelector('option[selected]');
        if (selectedOpt && selectedOpt.getAttribute('data-branche')) {
            var brancheId = selectedOpt.getAttribute('data-branche');
            document.getElementById('selectBranche').value = brancheId;
            document.getElementById('brancheInput').value  = brancheId;
            filtrerSpecialites(selectedOpt.value);
        }
    });

    function filtrerSpecialites(valeurAConserver) {
        var brancheId = document.getElementById('selectBranche').value;
        var selectSp  = document.getElementById('selectSpecialite');

        // Mettre à jour le champ branche caché
        document.getElementById('brancheInput').value = brancheId;

        // Reconstruire les options
        selectSp.innerHTML = '';

        var optDefault = document.createElement('option');
        optDefault.value = '';
        optDefault.textContent = brancheId
            ? '-- Choisir une spécialité --'
            : '-- Choisir d\'abord une branche --';
        selectSp.appendChild(optDefault);

        if (!brancheId) return;

        toutesSpecialites.forEach(function(sp) {
            if (sp.branche === brancheId) {
                var opt = document.createElement('option');
                opt.value = sp.value;
                opt.textContent = sp.label;
                opt.setAttribute('data-branche', sp.branche);
                if (valeurAConserver && sp.value === valeurAConserver) {
                    opt.selected = true;
                }
                selectSp.appendChild(opt);
            }
        });
    }

    function selectionnerRole(role) {
        document.getElementById('roleInput').value = role;

        var optEns   = document.getElementById('optionEnseignant');
        var optAdmin = document.getElementById('optionAdmin');
        var secEns   = document.getElementById('sectionEnseignant');

        optEns.className   = 'role-option';
        optAdmin.className = 'role-option';

        if (role === 'admin') {
            optAdmin.classList.add('selected-admin');
            secEns.classList.add('masque');
        } else {
            optEns.classList.add('selected-enseignant');
            secEns.classList.remove('masque');
        }
    }
</script>
</body>
</html>