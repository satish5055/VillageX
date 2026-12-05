package com.villagex.controller;

import com.villagex.model.CustomerOrder;
import com.villagex.model.Delivery;
import com.villagex.service.DeliveryService;
import com.villagex.service.OrderService;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/customer/delivery")
public class CustomerDeliveryServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();
    private final DeliveryService deliveryService = new DeliveryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Long userId = (Long) session.getAttribute("userId");
        boolean isAdmin = SecurityUtil.ROLE_ADMIN.equals(session.getAttribute("role"));
        Long orderId = ValidationUtil.parseId(req.getParameter("orderId"));

        CustomerOrder order = orderService.getOrderForViewer(userId, isAdmin, orderId);
        if (order == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Delivery delivery = deliveryService.getDeliveryForOrder(orderId);
        req.setAttribute("order", order);
        req.setAttribute("delivery", delivery);
        req.getRequestDispatcher("/WEB-INF/views/customer/delivery.jsp").forward(req, resp);
    }
}
