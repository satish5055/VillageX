package com.villagex.controller;

import com.villagex.dao.BusinessDAO;
import com.villagex.service.EcosystemService;
import com.villagex.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/ecosystem/community")
public class CommunityServlet extends HttpServlet {

    private final EcosystemService ecosystemService = new EcosystemService();
    private final BusinessDAO businessDAO = new BusinessDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        String postType = req.getParameter("type");
        req.setAttribute("selectedType", postType != null ? postType.trim().toUpperCase() : "ALL");
        req.setAttribute("posts", ecosystemService.listCommunityPosts(postType));
        req.setAttribute("directoryBusinesses", businessDAO.findApprovedByEcosystem("ALL"));
        req.getRequestDispatcher("/WEB-INF/views/ecosystem/community.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            doGet(req, resp);
            return;
        }

        try {
            String rawDate = req.getParameter("eventDate");
            LocalDate eventDate = (rawDate != null && !rawDate.isBlank()) ? LocalDate.parse(rawDate.trim()) : null;
            ecosystemService.createCommunityPost(
                    userId,
                    req.getParameter("postType"),
                    req.getParameter("title"),
                    req.getParameter("content"),
                    eventDate,
                    req.getParameter("location"),
                    req.getParameter("villageName"),
                    req.getParameter("district"),
                    req.getParameter("state")
            );
            CsrfUtil.rotateToken(req);
            req.setAttribute("success", "Community post published.");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
