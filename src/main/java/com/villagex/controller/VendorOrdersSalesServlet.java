package com.villagex.controller;

import com.villagex.model.Business;
import com.villagex.model.CustomerOrder;
import com.villagex.model.OrderItem;
import com.villagex.service.OrderService;
import com.villagex.service.VendorService;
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
import java.util.List;

@WebServlet(urlPatterns = {"/vendor/orders", "/vendor/sales"})
public class VendorOrdersSalesServlet extends HttpServlet {

    private final VendorService vendorService = new VendorService();
    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        Business business = vendorService.getPrimaryBusinessForOwner(userId);
        req.setAttribute("business", business);

        List<CustomerOrder> orders = business != null
                ? orderService.listVendorOrders(business.getBusinessId())
                : List.of();

        BigDecimal totalRevenue = BigDecimal.ZERO;
        long totalUnits = 0;
        long completedOrders = 0;
        for (CustomerOrder order : orders) {
            if (!"CANCELLED".equalsIgnoreCase(order.getOrderStatus())
                    && !"RETURNED".equalsIgnoreCase(order.getOrderStatus())) {
                totalRevenue = totalRevenue.add(order.getTotalAmount());
                for (OrderItem item : order.getItems()) {
                    totalUnits += item.getQuantity();
                }
            }
            if ("DELIVERED".equalsIgnoreCase(order.getOrderStatus())) {
                completedOrders++;
            }
        }

        req.setAttribute("orders", orders);
        req.setAttribute("totalRevenue", totalRevenue);
        req.setAttribute("totalUnits", totalUnits);
        req.setAttribute("completedOrders", completedOrders);

        if ("/vendor/sales".equals(req.getServletPath())) {
            req.getRequestDispatcher("/WEB-INF/views/vendor/sales.jsp").forward(req, resp);
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/vendor/orders.jsp").forward(req, resp);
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
        HttpSession session = req.getSession(false);
        Long userId = (Long) session.getAttribute("userId");
        boolean isAdmin = SecurityUtil.ROLE_ADMIN.equals(session.getAttribute("role"));
        Long orderId = ValidationUtil.parseId(req.getParameter("orderId"));
        String status = req.getParameter("orderStatus");

        try {
            orderService.updateOrderStatus(userId, isAdmin, orderId, status);
            CsrfUtil.rotateToken(req);
            req.setAttribute("success", "Order status updated to " + status + ".");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
