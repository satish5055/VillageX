package com.villagex.controller;

import com.villagex.model.Address;
import com.villagex.model.Cart;
import com.villagex.model.CartItem;
import com.villagex.model.CustomerOrder;
import com.villagex.service.OrderService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/customer/checkout")
public class CheckoutServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        Cart cart = orderService.getCart(userId);
        if (cart == null || cart.getItems().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/customer/cart");
            return;
        }

        List<Address> addresses = orderService.listAddresses(userId);
        Map<Long, BigDecimal> vendorSubtotals = new LinkedHashMap<>();
        BigDecimal totalNet = BigDecimal.ZERO;
        for (CartItem ci : cart.getItems()) {
            Long bizId = ci.getProduct().getBusiness().getBusinessId();
            BigDecimal lineNet = ci.getLineTotal();
            vendorSubtotals.merge(bizId, lineNet, BigDecimal::add);
            totalNet = totalNet.add(lineNet);
        }
        BigDecimal totalDeliveryFee = BigDecimal.ZERO;
        for (BigDecimal sub : vendorSubtotals.values()) {
            totalDeliveryFee = totalDeliveryFee.add(orderService.calculateDeliveryFee(sub));
        }

        req.setAttribute("cart", cart);
        req.setAttribute("addresses", addresses);
        req.setAttribute("vendorCount", vendorSubtotals.size());
        req.setAttribute("itemsTotal", totalNet);
        req.setAttribute("deliveryFee", totalDeliveryFee);
        req.setAttribute("grandTotal", totalNet.add(totalDeliveryFee));
        req.getRequestDispatcher("/WEB-INF/views/customer/checkout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session. Please try again.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            doGet(req, resp);
            return;
        }
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        Long addressId = ValidationUtil.parseId(req.getParameter("addressId"));
        String paymentMethod = req.getParameter("paymentMethod");

        try {
            List<CustomerOrder> placed = orderService.placeOrder(userId, addressId, paymentMethod);
            CsrfUtil.rotateToken(req);
            if ("ONLINE".equalsIgnoreCase(paymentMethod) && !placed.isEmpty()) {
                String ref = placed.get(0).getCheckoutReference();
                resp.sendRedirect(req.getContextPath() + "/customer/payment?ref=" + ref);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/customer/orders?placed=" + placed.size());
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }
}
