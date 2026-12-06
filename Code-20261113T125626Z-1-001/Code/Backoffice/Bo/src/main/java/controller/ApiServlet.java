package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

@WebServlet(urlPatterns = {
    "/api/cartes", "/api/branches", "/api/specialites",
    "/api/differentiels", "/api/questions", "/api/bareme"  // ✅ ajouté
})
public class ApiServlet extends HttpServlet {

    private final CarteDAO        carteDAO        = new CarteDAO();
    private final BrancheDAO      brancheDAO      = new BrancheDAO();
    private final SpecialiteDAO   specialiteDAO   = new SpecialiteDAO();
    private final DifferentielDAO differentielDAO = new DifferentielDAO();
    private final QuestionQCMDAO  questionDAO     = new QuestionQCMDAO();
    private final BaremeDAO       baremeDAO       = new BaremeDAO(); // ✅ ajouté

    private final Gson gson = new GsonBuilder()
        .addSerializationExclusionStrategy(new ExclusionStrategy() {
            @Override public boolean shouldSkipField(FieldAttributes f) {
                return f.getName().equals("enseignantId");
            }
            @Override public boolean shouldSkipClass(Class<?> clazz) { return false; }
        })
        .create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setContentType("application/json; charset=UTF-8");
        res.setCharacterEncoding("UTF-8");

        String path = req.getServletPath();

        if ("/api/branches".equals(path)) {
            res.getWriter().write(gson.toJson(brancheDAO.findAll()));

        } else if ("/api/specialites".equals(path)) {
            String brancheId = req.getParameter("brancheId");
            List<Specialite> sp = (brancheId != null && !brancheId.isEmpty())
                ? specialiteDAO.findByBranche(Integer.parseInt(brancheId))
                : specialiteDAO.findAll();
            res.getWriter().write(gson.toJson(sp));

        } else if ("/api/differentiels".equals(path)) {
            String specialiteId = req.getParameter("specialiteId");
            List<int[]> liens = (specialiteId != null && !specialiteId.isEmpty())
                ? differentielDAO.findBySpecialite(Integer.parseInt(specialiteId))
                : differentielDAO.findAll();
            List<Map<String, Integer>> result = new ArrayList<>();
            for (int[] lien : liens) {
                Map<String, Integer> map = new HashMap<>();
                map.put("carteId", lien[0]);
                map.put("differentielId", lien[1]);
                result.add(map);
            }
            res.getWriter().write(gson.toJson(result));

        } else if ("/api/questions".equals(path)) {
            String specialiteId = req.getParameter("specialiteId");
            if (specialiteId != null && !specialiteId.isEmpty()) {
                List<QuestionQCM> questions =
                    questionDAO.findBySpecialiteId(Integer.parseInt(specialiteId));
                res.getWriter().write(gson.toJson(questions));
            } else {
                res.getWriter().write("[]");
            }

        } else if ("/api/bareme".equals(path)) {
            // ✅ Barème d'une spécialité
            String specialiteId = req.getParameter("specialiteId");
            if (specialiteId != null && !specialiteId.isEmpty()) {
                List<Bareme> baremes =
                    baremeDAO.findBySpecialite(Integer.parseInt(specialiteId));
                res.getWriter().write(gson.toJson(baremes));
            } else {
                res.getWriter().write("[]");
            }

        } else {
            // /api/cartes
            String specialiteId = req.getParameter("specialiteId");
            List<CarteMedicale> cartes = (specialiteId != null && !specialiteId.isEmpty())
                ? carteDAO.findBySpecialite(Integer.parseInt(specialiteId))
                : carteDAO.findAll();
            res.getWriter().write(gson.toJson(cartes));
        }
    }
}