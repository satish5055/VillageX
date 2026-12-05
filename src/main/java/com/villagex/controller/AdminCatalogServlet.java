package com.villagex.controller;

import com.villagex.dao.ProductCategoryDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.Product;
import com.villagex.model.ProductCategory;
import com.villagex.model.Village;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/products", "/admin/categories", "/admin/villages"})
public class AdminCatalogServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final ProductCategoryDAO categoryDAO = new ProductCategoryDAO();
    private final VillageDAO villageDAO = new VillageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        String path = req.getServletPath();
        if ("/admin/categories".equals(path)) {
            categoryDAO.seedDefaultCategoriesIfEmpty();
            req.setAttribute("categories", categoryDAO.findAll());
            req.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(req, resp);
            return;
        }
        if ("/admin/villages".equals(path)) {
            req.setAttribute("villages", villageDAO.findAll());
            req.getRequestDispatcher("/WEB-INF/views/admin/villages.jsp").forward(req, resp);
            return;
        }
        req.setAttribute("products", productDAO.findAllAdmin());
        req.getRequestDispatcher("/WEB-INF/views/admin/products.jsp").forward(req, resp);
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

        String path = req.getServletPath();
        String action = req.getParameter("action");

        try {
            if ("/admin/categories".equals(path)) {
                if ("toggle".equalsIgnoreCase(action)) {
                    Long catId = ValidationUtil.parseId(req.getParameter("categoryId"));
                    ProductCategory cat = categoryDAO.findById(catId);
                    if (cat != null) {
                        cat.setActive(!cat.isActive());
                        categoryDAO.save(cat);
                        req.setAttribute("success", "Category status updated.");
                    }
                } else {
                    String name = ValidationUtil.requireText(req.getParameter("name"), "Category name", 100);
                    String section = ValidationUtil.optionalText(req.getParameter("ecosystemSection"), "Section", 40);
                    String desc = ValidationUtil.optionalText(req.getParameter("description"), "Description", 500);
                    if (categoryDAO.findByName(name) != null) {
                        throw new IllegalArgumentException("Category already exists.");
                    }
                    ProductCategory cat = new ProductCategory(
                            name,
                            ProductCategoryDAO.toSlug(name),
                            section != null ? section.toUpperCase() : "GENERAL",
                            desc
                    );
                    categoryDAO.save(cat);
                    req.setAttribute("success", "Category created.");
                }
            } else if ("/admin/villages".equals(path)) {
                if ("toggle".equalsIgnoreCase(action)) {
                    Long vid = ValidationUtil.parseId(req.getParameter("villageId"));
                    Village v = villageDAO.findById(vid);
                    if (v != null) {
                        v.setActive(!v.isActive());
                        villageDAO.save(v);
                        req.setAttribute("success", "Village status updated.");
                    }
                } else {
                    String name = ValidationUtil.requireText(req.getParameter("villageName"), "Village name", 100);
                    String district = ValidationUtil.requireText(req.getParameter("district"), "District", 100);
                    String state = ValidationUtil.requireText(req.getParameter("state"), "State", 100);
                    String pincode = ValidationUtil.optionalPincode(req.getParameter("pincode"));
                    villageDAO.save(new Village(name, district, state, pincode));
                    req.setAttribute("success", "Village added to ecosystem.");
                }
            } else {
                Long productId = ValidationUtil.parseId(req.getParameter("productId"));
                Product product = productDAO.findById(productId);
                if (product == null) {
                    throw new IllegalArgumentException("Product not found.");
                }
                if ("delete".equalsIgnoreCase(action)) {
                    productDAO.deleteById(productId);
                    req.setAttribute("success", "Product deleted.");
                } else {
                    boolean nextActive = !product.isActive();
                    product.setActive(nextActive);
                    product.setProductStatus(nextActive ? (product.getStockQuantity() > 0 ? "ACTIVE" : "OUT_OF_STOCK") : "INACTIVE");
                    productDAO.update(product);
                    req.setAttribute("success", "Product visibility updated.");
                }
            }
            CsrfUtil.rotateToken(req);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
