package com.villagex.filter;

import com.villagex.dao.UserDAO;
import com.villagex.model.User;
import com.villagex.util.CsrfUtil;
import com.villagex.util.SecurityUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebFilter(urlPatterns = {
        "/customer/*",
        "/vendor/*",
        "/admin/*",
        "/delivery/*",
        "/profile",
        "/change-password"
})
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId)) {
            redirectToLogin(req, resp, false);
            return;
        }

        User user = userDAO.findById(userId);
        if (user == null || !user.isActiveAccount()) {
            session.invalidate();
            redirectToLogin(req, resp, true);
            return;
        }

        // Sync role/name in session in case admin updated it
        String role = user.getRole();
        session.setAttribute("role", role);
        session.setAttribute("userName", user.getFullName());
        CsrfUtil.ensureToken(req);

        String path = req.getServletPath();
        if (path == null) {
            path = "";
        }

        if (matchesSection(path, "/admin") && !SecurityUtil.ROLE_ADMIN.equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (matchesSection(path, "/vendor")
                && !(SecurityUtil.ROLE_VENDOR.equals(role) || SecurityUtil.ROLE_ADMIN.equals(role))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (matchesSection(path, "/delivery")
                && !(SecurityUtil.ROLE_DELIVERY_PARTNER.equals(role) || SecurityUtil.ROLE_ADMIN.equals(role))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (matchesSection(path, "/customer")
                && !(SecurityUtil.ROLE_CUSTOMER.equals(role) || SecurityUtil.ROLE_ADMIN.equals(role))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        chain.doFilter(request, response);
    }

    private static void redirectToLogin(HttpServletRequest req, HttpServletResponse resp, boolean suspended)
            throws IOException {
        if (suspended) {
            resp.sendRedirect(req.getContextPath() + "/login?suspended=1");
            return;
        }
        String servletPath = req.getServletPath() != null ? req.getServletPath() : "";
        String query = req.getQueryString();
        String next = query != null && !query.isBlank() ? servletPath + "?" + query : servletPath;
        resp.sendRedirect(req.getContextPath() + "/login?next="
                + URLEncoder.encode(next, StandardCharsets.UTF_8));
    }

    private static boolean matchesSection(String path, String prefix) {
        return path.equals(prefix) || path.startsWith(prefix + "/");
    }
}
