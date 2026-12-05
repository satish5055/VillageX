package com.villagex.controller;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.EcosystemDAO;
import com.villagex.dao.ProductCategoryDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Business;
import com.villagex.model.Product;
import com.villagex.model.ProductCategory;
import com.villagex.model.Service;
import com.villagex.model.Village;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"", "/home"})
public class HomeServlet extends HttpServlet {

    private final VillageDAO villageDAO = new VillageDAO();
    private final ProductCategoryDAO categoryDAO = new ProductCategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final BusinessDAO businessDAO = new BusinessDAO();
    private final EcosystemDAO ecosystemDAO = new EcosystemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        String selectedVillage = session != null && session.getAttribute("selectedVillage") instanceof String v ? v : null;

        categoryDAO.seedDefaultCategoriesIfEmpty();
        List<Village> villages = villageDAO.findActive();
        List<ProductCategory> categories = categoryDAO.findActive();
        List<Product> featuredProducts = productDAO.searchMarketplace(null, null, null, selectedVillage, "newest", 1, 8);
        List<Business> approvedBusinesses = businessDAO.findApprovedByEcosystem("ALL");
        List<Service> activeServices = ecosystemDAO.findActiveServices(null);

        req.setAttribute("villages", villages);
        req.setAttribute("categories", categories);
        req.setAttribute("featuredProducts", featuredProducts);
        req.setAttribute("localBusinesses", approvedBusinesses.size() > 6 ? approvedBusinesses.subList(0, 6) : approvedBusinesses);
        req.setAttribute("localServices", activeServices.size() > 4 ? activeServices.subList(0, 4) : activeServices);

        req.setAttribute("statVillages", villages.size());
        req.setAttribute("statBusinesses", approvedBusinesses.size());
        req.setAttribute("statProducts", productDAO.countMarketplace(null, null, null, null));
        req.setAttribute("statServices", activeServices.size());

        req.getRequestDispatcher("/WEB-INF/views/public/home.jsp").forward(req, resp);
    }
}
