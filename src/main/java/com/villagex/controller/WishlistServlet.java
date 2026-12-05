package com.villagex.controller;

import com.villagex.service.MarketplaceService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/customer/wishlist")
public class WishlistServlet extends HttpServlet {

    private final MarketplaceService marketplaceService = new MarketplaceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        req.setAttribute("wishlistItems", marketplaceService.getWishlist(userId));
        req.getRequestDispatcher("/WEB-INF/views/customer/wishlist.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        Long productId = ValidationUtil.parseId(req.getParameter("productId"));
        String redirect = ValidationUtil.safeInternalPath(req.getParameter("redirect"), req.getContextPath(), "/customer/wishlist");

        try {
            marketplaceService.toggleWishlist(userId, productId);
            CsrfUtil.rotateToken(req);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + redirect);
    }
}
