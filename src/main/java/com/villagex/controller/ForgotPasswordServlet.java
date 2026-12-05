package com.villagex.controller;

import com.villagex.service.AuthService;
import com.villagex.util.ConfigUtil;
import com.villagex.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        req.getRequestDispatcher("/forgot-password.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session. Please try again.");
            req.setAttribute("email", email != null ? email.trim() : "");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/forgot-password.jsp").forward(req, resp);
            return;
        }

        try {
            String baseUrl = ConfigUtil.get("VILLAGEX_APP_BASE_URL");
            if (baseUrl == null || baseUrl.isBlank()) {
                baseUrl = req.getScheme() + "://" + req.getServerName()
                        + ((req.getServerPort() == 80 || req.getServerPort() == 443) ? "" : ":" + req.getServerPort())
                        + req.getContextPath();
            }
            if (baseUrl.endsWith("/")) {
                baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
            }
            AuthService.PasswordResetResult result =
                    auth.initiatePasswordReset(email, baseUrl + "/reset-password");
            CsrfUtil.rotateToken(req);
            if (!result.smtpConfigured() || !result.emailSent()) {
                req.setAttribute("warning", result.message());
            } else {
                req.setAttribute("success", result.message());
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("email", email != null ? email.trim() : "");
        }
        req.getRequestDispatcher("/forgot-password.jsp").forward(req, resp);
    }
}
