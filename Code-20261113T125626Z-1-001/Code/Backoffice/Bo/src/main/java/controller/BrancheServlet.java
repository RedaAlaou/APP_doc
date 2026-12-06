package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import model.Branche;
import model.BrancheDAO;
import model.Personne;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/admin/branches")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024)
public class BrancheServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "C:/uploads/branches";

    private final BrancheDAO dao = new BrancheDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!isAdmin(req)) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");

        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            dao.delete(Integer.parseInt(req.getParameter("id")));
            res.sendRedirect(req.getContextPath() + "/admin/branches");

        } else if ("edit".equals(action)) {
            req.setAttribute("branche", dao.findById(Integer.parseInt(req.getParameter("id"))));
            req.getRequestDispatcher("/views/gestion-branches.jsp").forward(req, res);

        } else {
            req.setAttribute("branche", new Branche());
            req.setAttribute("branches", dao.findAll());
            req.getRequestDispatcher("/views/gestion-branches.jsp").forward(req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        if (!isAdmin(req)) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        req.setCharacterEncoding("UTF-8");

        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();

        Branche b = new Branche();
        b.setNom(req.getParameter("nom"));

        Part filePart = req.getPart("image");
        String iconeActuelle = req.getParameter("icone_actuelle");

        if (filePart != null && filePart.getSize() > 0) {
            String extension = filePart.getSubmittedFileName()
                    .substring(filePart.getSubmittedFileName().lastIndexOf('.'));
            String nomFichier = UUID.randomUUID().toString() + extension;
            filePart.write(UPLOAD_DIR + File.separator + nomFichier);
            b.setIcone("/docmystere-backoffice/uploads/branches/" + nomFichier);
        } else {
            b.setIcone(iconeActuelle);
        }

        String idParam = req.getParameter("id");
        if (idParam != null && !idParam.isEmpty()) {
            b.setId(Integer.parseInt(idParam));
            dao.update(b);
        } else {
            dao.save(b);
        }
        res.sendRedirect(req.getContextPath() + "/admin/branches");
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return false;
        Personne p = (Personne) s.getAttribute("personne");
        return p != null && p.isAdmin();
    }
}