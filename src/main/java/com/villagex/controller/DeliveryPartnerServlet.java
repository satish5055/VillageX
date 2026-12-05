package com.villagex.controller;

import com.villagex.model.Delivery;
import com.villagex.model.DeliveryPartner;
import com.villagex.service.DeliveryService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/delivery/dashboard", "/delivery/history"})
public class DeliveryPartnerServlet extends HttpServlet {

    private final DeliveryService deliveryService = new DeliveryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        DeliveryPartner partner = deliveryService.getPartnerByUserId(userId);
        req.setAttribute("partner", partner);

        List<Delivery> all = partner != null
                ? deliveryService.getDeliveriesForPartner(partner.getPartnerId())
                : List.of();
        List<Delivery> active = all.stream()
                .filter(d -> !"DELIVERED".equals(d.getDeliveryStatus())
                        && !"REJECTED".equals(d.getDeliveryStatus())
                        && !"FAILED".equals(d.getDeliveryStatus()))
                .toList();
        List<Delivery> history = all.stream()
                .filter(d -> "DELIVERED".equals(d.getDeliveryStatus())
                        || "REJECTED".equals(d.getDeliveryStatus())
                        || "FAILED".equals(d.getDeliveryStatus()))
                .toList();

        req.setAttribute("activeDeliveries", active);
        req.setAttribute("historyDeliveries", history);

        if ("/delivery/history".equals(req.getServletPath())) {
            req.getRequestDispatcher("/WEB-INF/views/delivery/history.jsp").forward(req, resp);
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/delivery/dashboard.jsp").forward(req, resp);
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
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        Long deliveryId = ValidationUtil.parseId(req.getParameter("deliveryId"));
        String status = req.getParameter("deliveryStatus");
        String notes = req.getParameter("notes");

        try {
            deliveryService.updateDeliveryStatus(userId, deliveryId, status, notes);
            CsrfUtil.rotateToken(req);
            req.setAttribute("success", "Delivery status updated to " + status + ".");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
