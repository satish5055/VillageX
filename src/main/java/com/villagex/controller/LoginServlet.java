package com.villagex.controller;

import com.villagex.model.User;
import com.villagex.service.AuthService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") != null
                && session.getAttribute("role") instanceof String role) {
            resp.sendRedirect(req.getContextPath() + SecurityUtil.dashboardPathForRole(role));
            return;
        }
        CsrfUtil.ensureToken(req);
        req.setAttribute("next", req.getParameter("next"));
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String next = req.getParameter("next");

        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session. Please try logging in again.");
            req.setAttribute("email", email != null ? email.trim() : "");
            req.setAttribute("next", next);
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        AuthService.AuthOutcome outcome = auth.authenticate(email, password);
        if (!outcome.isSuccess()) {
            req.setAttribute("error", outcome.error());
            req.setAttribute("email", email != null ? email.trim() : "");
            req.setAttribute("next", next);
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        User user = outcome.user();
        HttpSession oldSession = req.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = req.getSession(true);
        session.setAttribute("userId", user.getUserId());
        session.setAttribute("userName", user.getFullName());
        session.setAttribute("userEmail", user.getEmail());
        session.setAttribute("role", user.getRole());
        CsrfUtil.rotateToken(req);

        String defaultTarget = SecurityUtil.dashboardPathForRole(user.getRole());
        String target = ValidationUtil.safeInternalPath(next, req.getContextPath(), defaultTarget);
        if ("/login".equals(target) || "/login.jsp".equals(target) || "/register".equals(target)) {
            target = defaultTarget;
        }
        resp.sendRedirect(req.getContextPath() + target);
    }
}
