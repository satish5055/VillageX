package com.villagex.controller;

import com.villagex.model.CustomerOrder;
import com.villagex.service.OrderService;
import com.villagex.service.PaymentService;
import com.villagex.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(urlPatterns = {"/customer/payment", "/customer/payments"})
public class CustomerPaymentServlet extends HttpServlet {

    private final PaymentService paymentService = new PaymentService();
    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long userId = (Long) req.getSession(false).getAttribute("userId");

        if ("/customer/payments".equals(req.getServletPath())) {
            req.setAttribute("payments", paymentService.listCustomerPayments(userId));
            req.getRequestDispatcher("/WEB-INF/views/customer/payments.jsp").forward(req, resp);
            return;
        }

        String ref = req.getParameter("ref");
        List<CustomerOrder> matching = orderService.listCustomerOrders(userId).stream()
                .filter(o -> ref != null && ref.equals(o.getCheckoutReference()))
                .toList();
        if (matching.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/customer/orders");
            return;
        }

        BigDecimal totalAmount = matching.stream()
                .map(CustomerOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean configured = paymentService.isOnlineGatewayConfigured();
        req.setAttribute("checkoutRef", ref);
        req.setAttribute("orders", matching);
        req.setAttribute("totalAmount", totalAmount);
        req.setAttribute("gatewayConfigured", configured);

        if (configured) {
            try {
                String razorpayOrderId = paymentService.createRazorpayTestOrder(ref, totalAmount);
                req.setAttribute("razorpayOrderId", razorpayOrderId);
                req.setAttribute("razorpayKeyId", paymentService.getPublicKeyId());
                req.setAttribute("amountPaise", totalAmount.multiply(BigDecimal.valueOf(100)).longValueExact());
            } catch (RuntimeException e) {
                req.setAttribute("error", e.getMessage());
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/customer/payment.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        String ref = req.getParameter("checkoutRef");
        String action = req.getParameter("action");

        if ("switch_cod".equalsIgnoreCase(action)) {
            paymentService.switchOrdersToCod(userId, ref);
            CsrfUtil.rotateToken(req);
            resp.sendRedirect(req.getContextPath() + "/customer/orders?placed=1");
            return;
        }

        String rzpOrderId = req.getParameter("razorpay_order_id");
        String rzpPaymentId = req.getParameter("razorpay_payment_id");
        String rzpSignature = req.getParameter("razorpay_signature");

        try {
            paymentService.confirmOnlinePayment(userId, ref, rzpOrderId, rzpPaymentId, rzpSignature);
            CsrfUtil.rotateToken(req);
            resp.sendRedirect(req.getContextPath() + "/customer/payments?paid=1");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }
}
