package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import model.CarteDAO;
import model.ChoixReponse;
import model.QuestionQCM;
import model.QuestionQCMDAO;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@WebServlet("/qcm")
@MultipartConfig(
    maxFileSize    = 2 * 1024 * 1024,
    maxRequestSize = 5 * 1024 * 1024
)
public class QCMServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "C:/uploads/questions";
    private static final int    MIN_CHOIX  = 4;
    private static final int    MAX_CHOIX  = 10;

    private final CarteDAO       carteDAO = new CarteDAO();
    private final QuestionQCMDAO qcmDAO   = new QuestionQCMDAO();

    @Override
    public void init() throws ServletException {
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if (!isConnecte(req)) { res.sendRedirect("login"); return; }

        String action     = req.getParameter("action");
        String carteIdStr = req.getParameter("carteId");

        if (carteIdStr == null || carteIdStr.isEmpty()) {
            res.sendRedirect("cartes"); return;
        }
        int carteId = Integer.parseInt(carteIdStr);

        if ("delete".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                int questionId = Integer.parseInt(idStr);
                QuestionQCM q = qcmDAO.findById(questionId);
                if (q != null) supprimerImage(q.getImagePath());
                qcmDAO.delete(questionId);
            }
            res.sendRedirect("qcm?carteId=" + carteId);
            return;
        }

        // ✅ Charger la question à modifier pour pré-remplir le formulaire
        if ("edit".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                QuestionQCM qEdit = qcmDAO.findById(Integer.parseInt(idStr));
                req.setAttribute("questionEdit", qEdit);
            }
        }

        req.setAttribute("carte",     carteDAO.findById(carteId));
        req.setAttribute("questions", qcmDAO.findByCarteId(carteId));
        req.getRequestDispatcher("/views/gestion-qcm.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        if (!isConnecte(req)) { res.sendRedirect("login"); return; }

        req.setCharacterEncoding("UTF-8");

        int    carteId    = Integer.parseInt(req.getParameter("carteId"));
        String enonce     = req.getParameter("enonce");
        String questionIdStr = req.getParameter("questionId"); // ✅ ID pour la modification

        if (enonce == null || enonce.trim().isEmpty()) {
            req.setAttribute("erreur", "L'énoncé de la question est obligatoire.");
            req.setAttribute("carte",     carteDAO.findById(carteId));
            req.setAttribute("questions", qcmDAO.findByCarteId(carteId));
            req.getRequestDispatcher("/views/gestion-qcm.jsp").forward(req, res);
            return;
        }

        String[] bonnesTab = req.getParameterValues("bonneReponse");
        Set<String> bonnesSet = new HashSet<>();
        if (bonnesTab != null) bonnesSet.addAll(Arrays.asList(bonnesTab));

        List<ChoixReponse> choix = new ArrayList<>();
        for (int i = 0; i < MAX_CHOIX; i++) {
            String texte = req.getParameter("choix" + i);
            if (texte != null && !texte.trim().isEmpty()) {
                ChoixReponse cr = new ChoixReponse();
                cr.setTexte(texte.trim());
                cr.setBonneReponse(bonnesSet.contains(String.valueOf(i)));
                choix.add(cr);
            }
        }

        if (choix.size() < MIN_CHOIX) {
            req.setAttribute("erreur", "Une question doit avoir au minimum " + MIN_CHOIX + " choix.");
            req.setAttribute("carte",     carteDAO.findById(carteId));
            req.setAttribute("questions", qcmDAO.findByCarteId(carteId));
            req.getRequestDispatcher("/views/gestion-qcm.jsp").forward(req, res);
            return;
        }

        // Gestion image
        String imagePath = null;

        // ✅ En mode édition, conserver l'ancienne image si pas de nouvelle
        // Le nom vient du formulaire : on n'accepte qu'un simple nom de fichier
        String ancienneImage = nomFichierSur(req.getParameter("ancienneImage"));

        Part imagePart = req.getPart("imageQuestion");
        if (imagePart != null && imagePart.getSize() > 0) {
            String contentType = imagePart.getContentType();
            String fileName    = getFileName(imagePart);
            boolean isJpeg = (contentType != null && contentType.contains("jpeg"))
                          || (fileName != null && (fileName.toLowerCase().endsWith(".jpg")
                                                || fileName.toLowerCase().endsWith(".jpeg")));
            if (!isJpeg) {
                req.setAttribute("erreur", "Seuls les fichiers JPEG sont acceptés.");
                req.setAttribute("carte",     carteDAO.findById(carteId));
                req.setAttribute("questions", qcmDAO.findByCarteId(carteId));
                req.getRequestDispatcher("/views/gestion-qcm.jsp").forward(req, res);
                return;
            }
            if (imagePart.getSize() > 2 * 1024 * 1024) {
                req.setAttribute("erreur", "La taille de l'image ne doit pas dépasser 2 Mo.");
                req.setAttribute("carte",     carteDAO.findById(carteId));
                req.setAttribute("questions", qcmDAO.findByCarteId(carteId));
                req.getRequestDispatcher("/views/gestion-qcm.jsp").forward(req, res);
                return;
            }
            // ✅ Supprimer l'ancienne image si elle existe
            supprimerImage(ancienneImage);
            String uniqueName = UUID.randomUUID().toString() + ".jpg";
            try (InputStream is = imagePart.getInputStream()) {
                Files.copy(is, Paths.get(UPLOAD_DIR + "/" + uniqueName),
                           StandardCopyOption.REPLACE_EXISTING);
            }
            imagePath = uniqueName;
        } else {
            // Pas de nouvelle image : conserver l'ancienne
            imagePath = (ancienneImage != null && !ancienneImage.isEmpty()) ? ancienneImage : null;
        }

        QuestionQCM question = new QuestionQCM();
        question.setCarteId(carteId);
        question.setEnonce(enonce.trim());
        question.setChoix(choix);
        question.setImagePath(imagePath);

        // ✅ Mise à jour ou ajout selon présence de questionId
        if (questionIdStr != null && !questionIdStr.isEmpty()) {
            question.setId(Integer.parseInt(questionIdStr));
            qcmDAO.update(question);
        } else {
            qcmDAO.save(question);
        }

        res.sendRedirect("qcm?carteId=" + carteId);
    }

    private String getFileName(Part part) {
        String header = part.getHeader("content-disposition");
        if (header == null) return null;
        for (String token : header.split(";")) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return null;
    }

    /**
     * Retourne le nom s'il s'agit d'un simple nom de fichier (ex : uuid.jpg),
     * sinon null. Empêche les chemins du type "../../fichier".
     */
    private static String nomFichierSur(String nom) {
        if (nom == null) return null;
        nom = nom.trim();
        if (nom.isEmpty() || nom.contains("..") || !nom.matches("[A-Za-z0-9._-]+")) return null;
        return nom;
    }

    /** Supprime une image uniquement si elle se trouve bien dans UPLOAD_DIR. */
    private static void supprimerImage(String nom) {
        String sur = nomFichierSur(nom);
        if (sur == null) return;
        try {
            File dossier = new File(UPLOAD_DIR).getCanonicalFile();
            File img     = new File(dossier, sur).getCanonicalFile();
            if (dossier.equals(img.getParentFile()) && img.isFile()) img.delete();
        } catch (IOException ignored) { }
    }

    private boolean isConnecte(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null && s.getAttribute("personne") != null;
    }
}