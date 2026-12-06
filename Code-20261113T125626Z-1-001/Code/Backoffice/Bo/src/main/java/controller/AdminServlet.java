package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.BrancheDAO;
import model.Personne;
import model.PersonneDAO;
import model.SpecialiteDAO;

import java.io.IOException;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private final PersonneDAO   dao           = new PersonneDAO();
    private final BrancheDAO    brancheDAO    = new BrancheDAO();
    private final SpecialiteDAO specialiteDAO = new SpecialiteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!isAdmin(req)) { res.sendRedirect(req.getContextPath() + "/login"); return; }

        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            String avecCartes = req.getParameter("avecCartes");
            if ("true".equals(avecCartes)) {
                dao.deleteAvecCartes(id);
            } else {
                dao.deleteSansCartes(id);
            }
            res.sendRedirect(req.getContextPath() + "/admin");
        }else if ("edit".equals(action)) {
            req.setAttribute("enseignant",  dao.findById(Integer.parseInt(req.getParameter("id"))));
            req.setAttribute("branches",    brancheDAO.findAll());
            req.setAttribute("specialites", specialiteDAO.findAll());
            req.getRequestDispatcher("/views/formulaire-enseignant.jsp").forward(req, res);

        } else if ("new".equals(action)) {
            req.setAttribute("enseignant",  new Personne());
            req.setAttribute("branches",    brancheDAO.findAll());
            req.setAttribute("specialites", specialiteDAO.findAll());
            req.getRequestDispatcher("/views/formulaire-enseignant.jsp").forward(req, res);

        } else if ("resetPassword".equals(action)) {
            int    id      = Integer.parseInt(req.getParameter("id"));
            String nouveau = req.getParameter("nouveau");
            if (nouveau != null && !nouveau.isEmpty()) {
                dao.updatePassword(id, nouveau);
            }
            res.sendRedirect(req.getContextPath() + "/admin");

        } else {
            req.setAttribute("enseignants", dao.findAllPersonnel());
            req.getRequestDispatcher("/views/liste-enseignants.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!isAdmin(req)) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        req.setCharacterEncoding("UTF-8");

        String role = req.getParameter("role");
        if (role == null || (!role.equals("admin") && !role.equals("enseignant"))) {
            role = "enseignant";
        }

        Personne p = new Personne();
        p.setNom(req.getParameter("nom"));
        p.setPrenom(req.getParameter("prenom"));
        p.setEmail(req.getParameter("email"));
        p.setTelephone(req.getParameter("telephone"));
        p.setRole(role);

        if ("enseignant".equals(role)) {
            p.setSpecialite(req.getParameter("specialite"));
            p.setBranche(req.getParameter("branche"));
        } else {
            p.setSpecialite(null);
            p.setBranche(null);
        }

        String idParam = req.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            p.setId(Integer.parseInt(idParam));
            dao.update(p);
            String mdp = req.getParameter("motDePasse");
            if (mdp != null && !mdp.isEmpty()) {
                dao.updatePassword(p.getId(), mdp);
            }
        } else {
            p.setMotDePasse(req.getParameter("motDePasse"));
            dao.save(p);
        }
        res.sendRedirect(req.getContextPath() + "/admin");
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return false;
        Personne p = (Personne) s.getAttribute("personne");
        return p != null && p.isAdmin();
    }
}