package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import model.BrancheDAO;
import model.Personne;
import model.Specialite;
import model.SpecialiteDAO;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/admin/specialites")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024)
public class SpecialiteServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "C:/uploads/specialites";

    private final SpecialiteDAO dao        = new SpecialiteDAO();
    private final BrancheDAO    brancheDAO = new BrancheDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!isAdmin(req)) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            dao.delete(Integer.parseInt(req.getParameter("id")));
            res.sendRedirect(req.getContextPath() + "/admin/specialites");

        } else if ("edit".equals(action)) {
            req.setAttribute("specialite",  dao.findById(Integer.parseInt(req.getParameter("id"))));
            req.setAttribute("specialites", dao.findAll());
            req.setAttribute("branches",    brancheDAO.findAll());
            req.getRequestDispatcher("/views/gestion-specialites.jsp").forward(req, res);

        } else {
            req.setAttribute("specialite",  new Specialite());
            req.setAttribute("specialites", dao.findAll());
            req.setAttribute("branches",    brancheDAO.findAll());
            req.getRequestDispatcher("/views/gestion-specialites.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!isAdmin(req)) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        req.setCharacterEncoding("UTF-8");

        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();

        Specialite s = new Specialite();
        s.setNom(req.getParameter("nom"));
        s.setDescription(req.getParameter("description"));
        s.setBrancheId(Integer.parseInt(req.getParameter("brancheId")));

        Part filePart = req.getPart("image");
        String iconeActuelle = req.getParameter("icone_actuelle");

        if (filePart != null && filePart.getSize() > 0) {
            String extension = filePart.getSubmittedFileName()
                    .substring(filePart.getSubmittedFileName().lastIndexOf('.'));
            String nomFichier = UUID.randomUUID().toString() + extension;
            filePart.write(UPLOAD_DIR + File.separator + nomFichier);
            s.setIcone("/docmystere-backoffice/uploads/specialites/" + nomFichier);
        } else {
            s.setIcone(iconeActuelle);
        }

        String idParam = req.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            s.setId(Integer.parseInt(idParam));
            dao.update(s);
        } else {
            dao.save(s);
        }
        res.sendRedirect(req.getContextPath() + "/admin/specialites");
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return false;
        Personne p = (Personne) s.getAttribute("personne");
        return p != null && p.isAdmin();
    }
}