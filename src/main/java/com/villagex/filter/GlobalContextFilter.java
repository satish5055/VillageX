package com.villagex.filter;

import com.villagex.dao.CartDAO;
import com.villagex.dao.VillageDAO;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Populates shared navigation context (active villages, selected location, and customer cart badge)
 * across dynamic JSP views while skipping static asset requests.
 */
@WebFilter("/*")
public class GlobalContextFilter implements Filter {

    private final VillageDAO villageDAO = new VillageDAO();
    private final CartDAO cartDAO = new CartDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request instanceof HttpServletRequest req) {
            String path = req.getServletPath();
            if (path == null) {
                path = "";
            }
            if (!path.startsWith("/assets/") && !path.startsWith("/files/")) {
                String locParam = req.getParameter("location");
                if (locParam != null) {
                    HttpSession session = req.getSession(true);
                    String cleanLoc = locParam.trim();
                    if (cleanLoc.isEmpty() || "ALL".equalsIgnoreCase(cleanLoc)) {
                        session.removeAttribute("selectedVillage");
                    } else {
                        session.setAttribute("selectedVillage", cleanLoc);
                    }
                }
                try {
                    if (req.getAttribute("navVillages") == null) {
                        req.setAttribute("navVillages", villageDAO.findActive());
                    }
                    HttpSession session = req.getSession(false);
                    if (session != null && session.getAttribute("userId") instanceof Long userId) {
                        req.setAttribute("navCartCount", cartDAO.countItems(userId));
                    } else {
                        req.setAttribute("navCartCount", 0);
                    }
                } catch (RuntimeException ignored) {
                    req.setAttribute("navVillages", List.of());
                    req.setAttribute("navCartCount", 0);
                }
            }
        }
        chain.doFilter(request, response);
    }
}
