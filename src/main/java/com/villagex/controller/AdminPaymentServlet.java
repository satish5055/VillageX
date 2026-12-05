package com.villagex.controller;

import com.villagex.service.PaymentService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/admin/payments")
public class AdminPaymentServlet extends HttpServlet {

    private final PaymentService paymentService = new PaymentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        req.setAttribute("payments", paymentService.listAllPayments());
        req.setAttribute("gatewayConfigured", paymentService.isOnlineGatewayConfigured());
        req.getRequestDispatcher("/WEB-INF/views/admin/payments.jsp").forward(req, resp);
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
        try {
            Long paymentId = ValidationUtil.parseId(req.getParameter("paymentId"));
            BigDecimal amount = ValidationUtil.requirePositiveAmount(req.getParameter("refundAmount"), "Refund amount");
            String reason = req.getParameter("refundReason");
            paymentService.recordRefund(paymentId, amount, reason);
            CsrfUtil.rotateToken(req);
            req.setAttribute("success", "Refund recorded successfully.");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
