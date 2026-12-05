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

@WebServlet("/customer/reviews")
public class ReviewServlet extends HttpServlet {

    private final MarketplaceService marketplaceService = new MarketplaceService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        Long productId = ValidationUtil.parseId(req.getParameter("productId"));
        int rating = 0;
        try {
            rating = Integer.parseInt(req.getParameter("rating"));
        } catch (NumberFormatException ignored) {
        }
        String comment = req.getParameter("comment");

        try {
            marketplaceService.submitReview(userId, productId, rating, comment);
            CsrfUtil.rotateToken(req);
            resp.sendRedirect(req.getContextPath() + "/product?id=" + productId + "&reviewed=1");
        } catch (IllegalArgumentException e) {
            resp.sendRedirect(req.getContextPath() + "/product?id=" + (productId != null ? productId : "") + "&reviewError=1");
        }
    }
}
