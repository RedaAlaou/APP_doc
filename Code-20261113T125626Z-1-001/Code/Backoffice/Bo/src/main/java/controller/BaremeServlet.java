package controller;



import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Bareme;
import model.BaremeDAO;
import model.Personne;
import model.Specialite;
import model.SpecialiteDAO;

@WebServlet("/gestion-bareme")
public class BaremeServlet extends HttpServlet {

    private final BaremeDAO baremeDAO = new BaremeDAO();
    private final SpecialiteDAO specialiteDAO = new SpecialiteDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Vérification session enseignant
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("personne") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Personne personne = (Personne) session.getAttribute("personne");
        if (!"enseignant".equals(personne.getRole()) && !"admin".equals(personne.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Charger toutes les spécialités pour le sélecteur
        List<Specialite> specialites = specialiteDAO.findAll();
        request.setAttribute("specialites", specialites);

        // Si une spécialité est sélectionnée, charger ses barèmes
        String specialiteIdStr = request.getParameter("specialiteId");
        if (specialiteIdStr != null && !specialiteIdStr.isEmpty()) {
            try {
                int specialiteId = Integer.parseInt(specialiteIdStr);
                List<Bareme> baremes = baremeDAO.findBySpecialite(specialiteId);
                Specialite specialite = specialiteDAO.findById(specialiteId);
                request.setAttribute("baremes", baremes);
                request.setAttribute("specialiteSelectionnee", specialite);
                request.setAttribute("specialiteId", specialiteId);
            } catch (NumberFormatException e) {
                request.setAttribute("erreur", "Spécialité invalide.");
            }
        }

        // Message de succès ou erreur depuis redirect
        String msg = request.getParameter("msg");
        if (msg != null) request.setAttribute("msg", msg);
        String erreur = request.getParameter("erreur");
        if (erreur != null) request.setAttribute("erreur", erreur);

        request.getRequestDispatcher("/views/gestion-bareme.jsp")
        .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Vérification session
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("personne") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String specialiteIdStr = request.getParameter("specialiteId");

        if (specialiteIdStr == null || specialiteIdStr.isEmpty()) {
            redirect(response, request, null, "Veuillez sélectionner une spécialité.");
            return;
        }

        int specialiteId;
        try {
            specialiteId = Integer.parseInt(specialiteIdStr);
        } catch (NumberFormatException e) {
            redirect(response, request, null, "Spécialité invalide.");
            return;
        }

        if ("upsert".equals(action)) {
            handleUpsert(request, response, specialiteId);
        } else if ("supprimer".equals(action)) {
            handleSupprimer(request, response, specialiteId);
        } else if ("updateScoreFinal".equals(action)) {
            handleUpdateScoreFinal(request, response, specialiteId);
        } else {
            redirect(response, request, specialiteId, "Action inconnue.");
        }
    }

    // Ajouter ou modifier un barème
    private void handleUpsert(HttpServletRequest request, HttpServletResponse response,
                               int specialiteId) throws IOException {
        try {
            int nbBonnes = Integer.parseInt(request.getParameter("nbBonnesReponses"));
            double pointsBonne = Double.parseDouble(request.getParameter("pointsBonneReponse"));
            double pointsMauvaise = Double.parseDouble(request.getParameter("pointsMauvaiseReponse"));
            double pointsBonneNonCochee = Double.parseDouble(request.getParameter("pointsBonneNonCochee"));

            // Validation
            if (nbBonnes < 0) {
                redirect(response, request, specialiteId, "Le nombre de bonnes réponses ne peut pas être négatif.");
                return;
            }

            Bareme b = new Bareme(specialiteId, nbBonnes, pointsBonne, pointsMauvaise, pointsBonneNonCochee);
            boolean ok = baremeDAO.upsert(b);

            if (ok) {
                redirectSuccess(response, request, specialiteId, "Barème enregistré avec succès.");
            } else {
                redirect(response, request, specialiteId, "Erreur lors de l'enregistrement du barème.");
            }
        } catch (NumberFormatException e) {
            redirect(response, request, specialiteId, "Veuillez saisir des valeurs numériques valides.");
        }
    }

    // Supprimer un barème spécifique
    private void handleSupprimer(HttpServletRequest request, HttpServletResponse response,
                                  int specialiteId) throws IOException {
        try {
            int nbBonnes = Integer.parseInt(request.getParameter("nbBonnesReponses"));
            boolean ok = baremeDAO.deleteBySpecialiteAndNbBonnes(specialiteId, nbBonnes);
            if (ok) {
                redirectSuccess(response, request, specialiteId, "Barème supprimé avec succès.");
            } else {
                redirect(response, request, specialiteId, "Erreur lors de la suppression.");
            }
        } catch (NumberFormatException e) {
            redirect(response, request, specialiteId, "Paramètre invalide.");
        }
    }

    // Mettre à jour le score final de la spécialité
    private void handleUpdateScoreFinal(HttpServletRequest request, HttpServletResponse response,
                                         int specialiteId) throws IOException {
        try {
            double scoreFinal = Double.parseDouble(request.getParameter("scoreFinal"));
            if (scoreFinal <= 0) {
                redirect(response, request, specialiteId, "Le score final doit être supérieur à 0.");
                return;
            }
            boolean ok = specialiteDAO.updateScoreFinal(specialiteId, scoreFinal);
            if (ok) {
                redirectSuccess(response, request, specialiteId, "Score final mis à jour avec succès.");
            } else {
                redirect(response, request, specialiteId, "Erreur lors de la mise à jour du score final.");
            }
        } catch (NumberFormatException e) {
            redirect(response, request, specialiteId, "Veuillez saisir un score valide.");
        }
    }

    // Redirect avec erreur
    private void redirect(HttpServletResponse response, HttpServletRequest request,
                          Integer specialiteId, String erreur) throws IOException {
        String url = request.getContextPath() + "/gestion-bareme";
        if (specialiteId != null) url += "?specialiteId=" + specialiteId;
        url += (specialiteId != null ? "&" : "?") + "erreur=" + java.net.URLEncoder.encode(erreur, "UTF-8");
        response.sendRedirect(url);
    }

    // Redirect avec succès
    private void redirectSuccess(HttpServletResponse response, HttpServletRequest request,
                                  Integer specialiteId, String msg) throws IOException {
        String url = request.getContextPath() + "/gestion-bareme";
        if (specialiteId != null) url += "?specialiteId=" + specialiteId;
        url += (specialiteId != null ? "&" : "?") + "msg=" + java.net.URLEncoder.encode(msg, "UTF-8");
        response.sendRedirect(url);
    }
}