package com.villagex.controller;

import com.villagex.dao.NotificationDAO;
import com.villagex.dao.UserDAO;
import com.villagex.model.User;
import com.villagex.service.AuthService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        String roleFilter = req.getParameter("role");
        if (roleFilter == null || roleFilter.isBlank()) {
            roleFilter = "ALL";
        }
        req.setAttribute("roleFilter", roleFilter.toUpperCase());
        req.setAttribute("users", "ALL".equalsIgnoreCase(roleFilter)
                ? userDAO.findAll()
                : userDAO.findByRole(roleFilter.toUpperCase()));
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            doGet(req, resp);
            return;
        }
        Long actingAdminId = (Long) req.getSession(false).getAttribute("userId");
        Long targetUserId = ValidationUtil.parseId(req.getParameter("userId"));
        String status = req.getParameter("status");

        try {
            User updated = authService.updateAccountStatus(targetUserId, status, actingAdminId);
            notificationDAO.record(
                    updated,
                    "ACCOUNT_STATUS",
                    "Account status updated",
                    "Administrator set status to " + updated.getStatus() + " for " + updated.getEmail()
            );
            CsrfUtil.rotateToken(req);
            req.setAttribute("success", "Updated account status for " + updated.getEmail() + " to " + updated.getStatus() + ".");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
