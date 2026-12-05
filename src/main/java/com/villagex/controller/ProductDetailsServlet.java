package com.villagex.controller;

import com.villagex.model.Product;
import com.villagex.service.MarketplaceService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/product")
public class ProductDetailsServlet extends HttpServlet {

    private final MarketplaceService marketplaceService = new MarketplaceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long productId = ValidationUtil.parseId(req.getParameter("id"));
        Product product = marketplaceService.getVisibleProduct(productId);
        if (product == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        HttpSession session = req.getSession(false);
        boolean inWishlist = false;
        if (session != null && session.getAttribute("userId") instanceof Long userId) {
            inWishlist = marketplaceService.isInWishlist(userId, productId);
        }

        req.setAttribute("product", product);
        req.setAttribute("relatedProducts", marketplaceService.getRelatedProducts(product, 4));
        req.setAttribute("reviews", marketplaceService.getReviews(productId));
        req.setAttribute("avgRating", marketplaceService.getAverageRating(productId));
        req.setAttribute("inWishlist", inWishlist);
        req.getRequestDispatcher("/product-details.jsp").forward(req, resp);
    }
}
