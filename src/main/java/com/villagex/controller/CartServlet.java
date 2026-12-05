package com.villagex.controller;

import com.villagex.model.Cart;
import com.villagex.model.CartItem;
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

@WebServlet("/customer/cart")
public class CartServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        Cart cart = orderService.getCart(userId);
        BigDecimal subtotal = BigDecimal.ZERO;
        if (cart != null) {
            for (CartItem ci : cart.getItems()) {
                subtotal = subtotal.add(ci.getLineTotal());
            }
        }
        req.setAttribute("cart", cart);
        req.setAttribute("cartSubtotal", subtotal);
        req.getRequestDispatcher("/WEB-INF/views/customer/cart.jsp").forward(req, resp);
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
        String action = req.getParameter("action");
        Long productId = ValidationUtil.parseId(req.getParameter("productId"));

        try {
            if ("remove".equalsIgnoreCase(action)) {
                orderService.removeCartItem(userId, productId);
                req.setAttribute("success", "Item removed from cart.");
            } else if ("update".equalsIgnoreCase(action)) {
                int qty = ValidationUtil.requireNonNegativeInt(req.getParameter("quantity"), "Quantity");
                orderService.updateCartQuantity(userId, productId, qty);
                req.setAttribute("success", "Cart quantity updated.");
            } else {
                int qty = 1;
                if (req.getParameter("quantity") != null && !req.getParameter("quantity").isBlank()) {
                    qty = ValidationUtil.requireNonNegativeInt(req.getParameter("quantity"), "Quantity");
                }
                orderService.addToCart(userId, productId, qty);
                CsrfUtil.rotateToken(req);
                resp.sendRedirect(req.getContextPath() + "/customer/cart?added=1");
                return;
            }
            CsrfUtil.rotateToken(req);
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
