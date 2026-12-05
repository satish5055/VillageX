package com.villagex.controller;

import com.villagex.service.AuthService;
import com.villagex.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {

    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        String token = req.getParameter("token");
        req.setAttribute("token", token != null ? token.trim() : "");
        req.setAttribute("tokenValid", auth.isResetTokenValid(token));
        req.getRequestDispatcher("/reset-password.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String token = req.getParameter("token");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("token", token != null ? token.trim() : "");
            req.setAttribute("tokenValid", auth.isResetTokenValid(token));
            req.setAttribute("error", "Invalid or expired form session. Please try again.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/reset-password.jsp").forward(req, resp);
            return;
        }

        if (confirmPassword == null || !confirmPassword.equals(password)) {
            req.setAttribute("token", token != null ? token.trim() : "");
            req.setAttribute("tokenValid", auth.isResetTokenValid(token));
            req.setAttribute("error", "Passwords do not match.");
            req.getRequestDispatcher("/reset-password.jsp").forward(req, resp);
            return;
        }

        try {
            auth.resetPassword(token, password);
            CsrfUtil.rotateToken(req);
            resp.sendRedirect(req.getContextPath() + "/login?reset=1");
        } catch (IllegalArgumentException e) {
            req.setAttribute("token", token != null ? token.trim() : "");
            req.setAttribute("tokenValid", auth.isResetTokenValid(token));
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/reset-password.jsp").forward(req, resp);
        }
    }
}
