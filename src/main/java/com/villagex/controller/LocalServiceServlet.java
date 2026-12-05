package com.villagex.controller;

import com.villagex.dao.EcosystemDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.service.EcosystemService;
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
import java.math.BigDecimal;
import java.time.LocalDate;

@WebServlet(urlPatterns = {"/ecosystem/services", "/customer/services", "/vendor/services"})
public class LocalServiceServlet extends HttpServlet {

    private final EcosystemService ecosystemService = new EcosystemService();
    private final EcosystemDAO ecosystemDAO = new EcosystemDAO();
    private final VillageDAO villageDAO = new VillageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        String path = req.getServletPath();
        HttpSession session = req.getSession(false);

        if ("/customer/services".equals(path)) {
            Long userId = (Long) session.getAttribute("userId");
            req.setAttribute("bookings", ecosystemService.listCustomerBookings(userId));
            req.getRequestDispatcher("/WEB-INF/views/customer/services.jsp").forward(req, resp);
            return;
        }
        if ("/vendor/services".equals(path)) {
            Long userId = (Long) session.getAttribute("userId");
            req.setAttribute("services", ecosystemService.listProviderServices(userId));
            req.setAttribute("bookings", ecosystemService.listProviderBookings(userId));
            req.getRequestDispatcher("/WEB-INF/views/vendor/services.jsp").forward(req, resp);
            return;
        }

        String keyword = req.getParameter("q");
        String category = req.getParameter("category");
        String village = req.getParameter("village");
        req.setAttribute("q", keyword != null ? keyword.trim() : "");
        req.setAttribute("selectedCategory", category != null ? category.trim().toUpperCase() : "ALL");
        req.setAttribute("selectedVillage", village != null ? village.trim() : "");
        req.setAttribute("villages", villageDAO.findActive());
        req.setAttribute("services", ecosystemDAO.searchActiveServices(keyword, category, village));
        req.getRequestDispatcher("/WEB-INF/views/ecosystem/services.jsp").forward(req, resp);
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

        boolean isAdmin = SecurityUtil.ROLE_ADMIN.equals(session.getAttribute("role"));
        String action = req.getParameter("action");

        try {
            if ("create_service".equalsIgnoreCase(action)) {
                BigDecimal rate = ValidationUtil.requirePositiveAmount(req.getParameter("rateAmount"), "Service rate");
                ecosystemService.createService(
                        userId,
                        req.getParameter("serviceTitle"),
                        req.getParameter("serviceCategory"),
                        req.getParameter("description"),
                        rate,
                        req.getParameter("rateUnit"),
                        req.getParameter("contactPhone"),
                        req.getParameter("villageName"),
                        req.getParameter("district"),
                        req.getParameter("state")
                );
                req.setAttribute("success", "Service published successfully.");
            } else if ("booking_status".equalsIgnoreCase(action)) {
                Long bookingId = ValidationUtil.parseId(req.getParameter("bookingId"));
                ecosystemService.updateBookingStatus(userId, isAdmin, bookingId, req.getParameter("bookingStatus"));
                req.setAttribute("success", "Service booking status updated.");
            } else {
                Long serviceId = ValidationUtil.parseId(req.getParameter("serviceId"));
                LocalDate date = LocalDate.parse(req.getParameter("preferredDate"));
                ecosystemService.bookService(
                        userId,
                        serviceId,
                        date,
                        req.getParameter("serviceAddress"),
                        req.getParameter("contactPhone"),
                        req.getParameter("notes")
                );
                CsrfUtil.rotateToken(req);
                resp.sendRedirect(req.getContextPath() + "/customer/services?booked=1");
                return;
            }
            CsrfUtil.rotateToken(req);
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
