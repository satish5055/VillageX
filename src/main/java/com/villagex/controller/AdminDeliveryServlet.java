package com.villagex.controller;

import com.villagex.dao.OrderDAO;
import com.villagex.service.DeliveryService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/delivery")
public class AdminDeliveryServlet extends HttpServlet {

    private final DeliveryService deliveryService = new DeliveryService();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        req.setAttribute("partners", deliveryService.listPartners("ALL"));
        req.setAttribute("approvedPartners", deliveryService.listApprovedPartners());
        req.setAttribute("orders", orderDAO.findAll());
        req.setAttribute("deliveries", deliveryService.listAllDeliveries());
        req.getRequestDispatcher("/WEB-INF/views/admin/delivery.jsp").forward(req, resp);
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
        Long adminId = (Long) req.getSession(false).getAttribute("userId");
        String action = req.getParameter("action");

        try {
            if ("assign".equalsIgnoreCase(action)) {
                Long orderId = ValidationUtil.parseId(req.getParameter("orderId"));
                Long partnerId = ValidationUtil.parseId(req.getParameter("partnerId"));
                deliveryService.assignDelivery(orderId, partnerId, req.getParameter("notes"));
                req.setAttribute("success", "Delivery partner assigned to order.");
            } else {
                Long partnerId = ValidationUtil.parseId(req.getParameter("partnerId"));
                boolean approve = "approve".equalsIgnoreCase(action);
                deliveryService.reviewPartner(partnerId, adminId, approve, req.getParameter("reason"));
                req.setAttribute("success", approve ? "Delivery partner approved." : "Delivery partner rejected.");
            }
            CsrfUtil.rotateToken(req);
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
