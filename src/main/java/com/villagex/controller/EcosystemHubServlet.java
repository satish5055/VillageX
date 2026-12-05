package com.villagex.controller;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Business;
import com.villagex.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {
        "/ecosystem/agriculture",
        "/ecosystem/dairy",
        "/ecosystem/women",
        "/ecosystem/directory"
})
public class EcosystemHubServlet extends HttpServlet {

    private final BusinessDAO businessDAO = new BusinessDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final VillageDAO villageDAO = new VillageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        String keyword = req.getParameter("q");
        String category = req.getParameter("category");
        String village = req.getParameter("village");
        String businessType = req.getParameter("type");

        String section;
        String hubTitle;
        String hubSubtitle;
        String targetView;

        if ("/ecosystem/agriculture".equals(path)) {
            section = "AGRICULTURE";
            hubTitle = "Agriculture Hub";
            hubSubtitle = "Seeds, bio-fertilizers, farming equipment, fresh crops, and verified farmer profiles";
            targetView = "/WEB-INF/views/ecosystem/agriculture.jsp";
        } else if ("/ecosystem/women".equals(path)) {
            section = "WOMEN_ENTREPRENEUR";
            hubTitle = "Women Entrepreneurs";
            hubSubtitle = "Celebrating women-led village enterprises, homemade foods, textiles, and handicrafts";
            targetView = "/WEB-INF/views/ecosystem/women.jsp";
        } else if ("/ecosystem/directory".equals(path)) {
            section = "ALL";
            hubTitle = "Village Business Directory";
            hubSubtitle = "Discover verified local businesses, shops, farms, and service providers by village";
            targetView = "/WEB-INF/views/ecosystem/directory.jsp";
        } else {
            section = "DAIRY";
            hubTitle = "Dairy & Livestock Hub";
            hubSubtitle = "Fresh milk, bilona ghee, paneer, livestock care, and verified dairy farms";
            targetView = "/WEB-INF/views/ecosystem/dairy.jsp";
        }

        List<Business> businesses = businessDAO.searchApproved(keyword, businessType, section, village);
        List<Product> products = productDAO.searchMarketplace(
                keyword, category, "ALL".equals(section) ? null : section, village, "newest", 1, 12
        );

        req.setAttribute("section", section);
        req.setAttribute("hubTitle", hubTitle);
        req.setAttribute("hubSubtitle", hubSubtitle);
        req.setAttribute("businesses", businesses);
        req.setAttribute("products", products);
        req.setAttribute("villages", villageDAO.findActive());
        req.setAttribute("businessTypes", businessDAO.findDistinctApprovedTypes());
        req.setAttribute("q", keyword != null ? keyword.trim() : "");
        req.setAttribute("selectedCategory", category != null ? category.trim() : "");
        req.setAttribute("selectedVillage", village != null ? village.trim() : "");
        req.setAttribute("selectedType", businessType != null ? businessType.trim() : "");

        req.getRequestDispatcher(targetView).forward(req, resp);
    }
}
