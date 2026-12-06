package controller;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Personne;
import model.PersonneDAO;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final PersonneDAO dao = new PersonneDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        // Toujours afficher le formulaire de login
        // Invalider la session existante si présente
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        // Anti-cache pour éviter que le navigateur revienne en arrière
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        req.getRequestDispatcher("/views/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String mdp   = req.getParameter("password");

        Personne personne = dao.findByEmailAndPassword(email, mdp);

        if (personne != null) {
            HttpSession session = req.getSession();
            session.setAttribute("personne", personne);
            // Admin → gestion enseignants / Enseignant → ses cartes
            res.sendRedirect(personne.isAdmin() ? "admin" : "cartes");
        } else {
            req.setAttribute("erreur", "Email ou mot de passe incorrect.");
            req.getRequestDispatcher("/views/login.jsp").forward(req, res);
        }
    }
}