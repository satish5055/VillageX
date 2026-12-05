package com.villagex.controller;

import com.villagex.dao.BusinessDAO;
import com.villagex.model.Business;
import com.villagex.util.FileStorageUtil;
import com.villagex.util.SecurityUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Serves uploaded product images publicly and restricts vendor verification documents
 * to admins and the owning vendor.
 */
@WebServlet("/files/*")
public class FileDownloadServlet extends HttpServlet {

    private final BusinessDAO businessDAO = new BusinessDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String relative = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;

        if (relative.startsWith("vendor-docs/")) {
            HttpSession session = req.getSession(false);
            if (session == null || !(session.getAttribute("userId") instanceof Long userId)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            String role = (String) session.getAttribute("role");
            if (!SecurityUtil.ROLE_ADMIN.equals(role)) {
                List<Business> owned = businessDAO.findByOwnerId(userId);
                boolean ownsDoc = owned.stream().anyMatch(b -> relative.equals(b.getDocumentPath()));
                if (!ownsDoc) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
            }
        } else if (!relative.startsWith("product-images/")) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path file = FileStorageUtil.resolveStoredPath(relative);
        if (file == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        resp.setContentType(FileStorageUtil.contentTypeFor(file));
        resp.setContentLengthLong(Files.size(file));
        resp.setHeader("Content-Disposition", "inline; filename=\"" + file.getFileName().toString() + "\"");
        Files.copy(file, resp.getOutputStream());
    }
}
