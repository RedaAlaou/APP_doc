package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.BrancheDAO;
import model.CarteDAO;
import model.CarteMedicale;
import model.Personne;
import model.SpecialiteDAO;

import java.io.IOException;

@WebServlet("/cartes")
public class CarteServlet extends HttpServlet {

    private final CarteDAO      carteDAO      = new CarteDAO();
    private final SpecialiteDAO specialiteDAO = new SpecialiteDAO();
    private final BrancheDAO    brancheDAO    = new BrancheDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        Personne p = getEnseignant(req);
        if (p == null) { res.sendRedirect("login"); return; }

        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            carteDAO.delete(Integer.parseInt(req.getParameter("id")));
            res.sendRedirect("cartes");

        } else if ("edit".equals(action)) {
            req.setAttribute("carte",      carteDAO.findById(Integer.parseInt(req.getParameter("id"))));
            req.setAttribute("specialites", specialiteDAO.findAll());
            req.setAttribute("branches",    brancheDAO.findAll());
            req.getRequestDispatcher("/views/formulaire-carte.jsp").forward(req, res);

        } else if ("new".equals(action)) {
            req.setAttribute("carte",      new CarteMedicale());
            req.setAttribute("specialites", specialiteDAO.findAll());
            req.setAttribute("branches",    brancheDAO.findAll());
            req.getRequestDispatcher("/views/formulaire-carte.jsp").forward(req, res);

        } else {
            req.setAttribute("cartes",   carteDAO.findByEnseignant(p.getId()));
            req.setAttribute("personne", p);
            req.getRequestDispatcher("/views/liste-cartes.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        Personne p = getEnseignant(req);
        if (p == null) { res.sendRedirect("login"); return; }

        req.setCharacterEncoding("UTF-8");

        CarteMedicale carte = new CarteMedicale();
        carte.setEnseignantId(p.getId());
        carte.setSpecialiteId(Integer.parseInt(req.getParameter("specialiteId")));
        carte.setNom(req.getParameter("nom"));
        carte.setCategorie(req.getParameter("categorie"));
        carte.setAppareil(req.getParameter("appareil"));
        carte.setLocalisation(req.getParameter("localisation"));
        carte.setFonction(req.getParameter("fonction"));
        carte.setContexte(req.getParameter("contexte"));
        carte.setDefinition(req.getParameter("definition"));
        carte.setSignesCliniques(req.getParameter("signesCliniques"));
        carte.setPieges(req.getParameter("pieges"));
        carte.setResume(req.getParameter("resume"));

        String idParam = req.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            carte.setId(Integer.parseInt(idParam));
            carteDAO.update(carte);
        } else {
            carteDAO.save(carte);
        }
        res.sendRedirect("cartes");
    }

    private Personne getEnseignant(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return null;
        Personne p = (Personne) s.getAttribute("personne");
        if (p == null || p.isAdmin()) return null;
        return p;
    }
}