package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.CarteDAO;
import model.DifferentielDAO;
import model.Personne;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/differentiels")
public class DifferentielServlet extends HttpServlet {

    private final CarteDAO        carteDAO = new CarteDAO();
    private final DifferentielDAO diffDAO  = new DifferentielDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!isConnecte(req)) { res.sendRedirect("login"); return; }

        int carteId = Integer.parseInt(req.getParameter("carteId"));
        Personne p  = getPersonne(req);

        req.setAttribute("carte",           carteDAO.findById(carteId));
        req.setAttribute("toutesCartes",    carteDAO.findByEnseignant(p.getId()));
        req.setAttribute("differentielIds", diffDAO.findDifferentielIds(carteId));

        req.getRequestDispatcher("/views/gestion-differentiels.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!isConnecte(req)) { res.sendRedirect("login"); return; }

        int      carteId = Integer.parseInt(req.getParameter("carteId"));
        String[] checked = req.getParameterValues("differentielIds");

        List<Integer> ids = new ArrayList<>();
        if (checked != null) {
            for (String id : checked) ids.add(Integer.parseInt(id));
        }

        diffDAO.saveDifferentiels(carteId, ids);
        res.sendRedirect("cartes");
    }

    private boolean isConnecte(HttpServletRequest req) {
        return getPersonne(req) != null;
    }

    private Personne getPersonne(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return null;
        return (Personne) s.getAttribute("personne");
    }
}
