package com.villagex.controller;

import com.villagex.dao.ProductDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Product;
import com.villagex.service.MarketplaceService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/products")
public class ProductListServlet extends HttpServlet {

    private static final int PAGE_SIZE = 12;

    private final MarketplaceService marketplaceService = new MarketplaceService();
    private final ProductDAO productDAO = new ProductDAO();
    private final VillageDAO villageDAO = new VillageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String keyword = req.getParameter("q");
        String category = req.getParameter("category");
        String ecosystem = req.getParameter("ecosystem");
        String village = req.getParameter("village");
        String sortBy = req.getParameter("sort");
        int page = parsePositiveInt(req.getParameter("page"), 1);

        HttpSession session = req.getSession(false);
        if ("1".equals(req.getParameter("reset"))) {
            if (session != null) {
                session.removeAttribute("selectedVillage");
            }
            village = null;
        } else if (village == null && session != null && session.getAttribute("selectedVillage") instanceof String v) {
            village = v;
        } else if ("ALL".equalsIgnoreCase(village)) {
            village = null;
            if (session != null) {
                session.removeAttribute("selectedVillage");
            }
        }

        long totalCount = marketplaceService.countProducts(keyword, category, ecosystem, village);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }

        List<Product> products = marketplaceService.searchProducts(
                keyword, category, ecosystem, village, sortBy, page, PAGE_SIZE
        );

        req.setAttribute("products", products);
        req.setAttribute("totalCount", totalCount);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("categories", productDAO.findDistinctCategories());
        req.setAttribute("villages", villageDAO.findActive());
        req.setAttribute("q", keyword != null ? keyword.trim() : "");
        req.setAttribute("selectedCategory", category != null ? category.trim() : "");
        req.setAttribute("selectedEcosystem", ecosystem != null ? ecosystem.trim() : "");
        req.setAttribute("selectedVillage", village != null ? village.trim() : "");
        req.setAttribute("selectedSort", sortBy != null ? sortBy.trim() : "newest");

        req.getRequestDispatcher("/marketplace.jsp").forward(req, resp);
    }

    private static int parsePositiveInt(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
