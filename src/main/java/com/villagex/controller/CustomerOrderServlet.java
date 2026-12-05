package com.villagex.controller;

import com.villagex.model.CustomerOrder;
import com.villagex.service.OrderService;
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

@WebServlet(urlPatterns = {"/customer/orders", "/customer/order", "/customer/order/invoice"})
public class CustomerOrderServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        HttpSession session = req.getSession(false);
        Long userId = (Long) session.getAttribute("userId");
        boolean isAdmin = SecurityUtil.ROLE_ADMIN.equals(session.getAttribute("role"));
        String path = req.getServletPath();

        if ("/customer/order".equals(path) || "/customer/order/invoice".equals(path)) {
            Long orderId = ValidationUtil.parseId(req.getParameter("id"));
            CustomerOrder order = orderService.getOrderForViewer(userId, isAdmin, orderId);
            if (order == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("order", order);
            if ("/customer/order/invoice".equals(path)) {
                req.getRequestDispatcher("/WEB-INF/views/customer/invoice.jsp").forward(req, resp);
                return;
            }
            req.getRequestDispatcher("/WEB-INF/views/customer/order-details.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("orders", orderService.listCustomerOrders(userId));
        req.getRequestDispatcher("/WEB-INF/views/customer/orders.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        Long orderId = ValidationUtil.parseId(req.getParameter("orderId"));
        String action = req.getParameter("action");
        String reason = req.getParameter("reason");

        try {
            if ("return".equalsIgnoreCase(action)) {
                orderService.requestReturnByCustomer(userId, orderId, reason);
            } else {
                orderService.cancelOrderByCustomer(userId, orderId, reason);
            }
            CsrfUtil.rotateToken(req);
            resp.sendRedirect(req.getContextPath() + "/customer/order?id=" + orderId + "&updated=1");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("order", orderService.getOrderForViewer(userId, false, orderId));
            req.getRequestDispatcher("/WEB-INF/views/customer/order-details.jsp").forward(req, resp);
        }
    }
}
