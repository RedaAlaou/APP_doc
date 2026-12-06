package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.*;
import java.nio.file.Files;

@WebServlet("/uploads/*")
public class ImageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String pathInfo = req.getPathInfo(); // ex: /branches/nom_fichier.jpg
        if (pathInfo == null) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        File racine = new File("C:/uploads").getCanonicalFile();
        File file   = new File(racine, pathInfo).getCanonicalFile();

        // Refuser tout fichier situé hors de C:/uploads (ex : /../../windows/...)
        if (!file.toPath().startsWith(racine.toPath()) || !file.isFile()) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String type = Files.probeContentType(file.toPath());
        res.setContentType(type != null ? type : "application/octet-stream");
        res.setContentLengthLong(file.length());

        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                res.getOutputStream().write(buffer, 0, bytesRead);
            }
        }
    }
}