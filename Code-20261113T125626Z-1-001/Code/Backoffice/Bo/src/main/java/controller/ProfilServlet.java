package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Personne;
import model.PersonneDAO;

import java.io.IOException;

@WebServlet("/profil")
public class ProfilServlet extends HttpServlet {

    private final PersonneDAO dao = new PersonneDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Personne p = getPersonne(req);
        if (p == null) { res.sendRedirect("login"); return; }
        req.setAttribute("personne", p);
        req.getRequestDispatcher("/views/profil.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Personne p = getPersonne(req);
        if (p == null) { res.sendRedirect("login"); return; }
        req.setCharacterEncoding("UTF-8");

        String ancienMdp   = req.getParameter("ancienMdp");
        String nouveauMdp  = req.getParameter("nouveauMdp");
        String confirmMdp  = req.getParameter("confirmMdp");

        // Vérification confirmation
        if (!nouveauMdp.equals(confirmMdp)) {
            req.setAttribute("personne", p);
            req.setAttribute("erreur", "Le nouveau mot de passe et la confirmation ne correspondent pas.");
            req.getRequestDispatcher("/views/profil.jsp").forward(req, res);
            return;
        }

        // Vérification ancien mot de passe + mise à jour
        boolean ok = dao.updateOwnPassword(p.getId(), ancienMdp, nouveauMdp);
        if (ok) {
            req.setAttribute("personne", p);
            req.setAttribute("succes", "Mot de passe modifié avec succès.");
            req.getRequestDispatcher("/views/profil.jsp").forward(req, res);
        } else {
            req.setAttribute("personne", p);
            req.setAttribute("erreur", "Ancien mot de passe incorrect.");
            req.getRequestDispatcher("/views/profil.jsp").forward(req, res);
        }
    }

    private Personne getPersonne(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return null;
        return (Personne) s.getAttribute("personne");
    }
}
