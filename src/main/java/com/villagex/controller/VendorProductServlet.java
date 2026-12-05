package com.villagex.controller;

import com.villagex.model.Business;
import com.villagex.model.Product;
import com.villagex.service.ProductService;
import com.villagex.service.VendorService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.FileStorageUtil;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/vendor/products")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 3 * 1024 * 1024,
        maxRequestSize = 12 * 1024 * 1024
)
public class VendorProductServlet extends HttpServlet {

    private final ProductService productService = new ProductService();
    private final VendorService vendorService = new VendorService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        HttpSession session = req.getSession(false);
        Long userId = (Long) session.getAttribute("userId");
        boolean isAdmin = SecurityUtil.ROLE_ADMIN.equals(session.getAttribute("role"));

        Business business = vendorService.getPrimaryBusinessForOwner(userId);
        req.setAttribute("business", business);
        req.setAttribute("categories", productService.listActiveCategories());

        String action = req.getParameter("action");
        if ("new".equalsIgnoreCase(action)) {
            if (!isAdmin && (business == null || !business.isApproved())) {
                req.setAttribute("error", "Your business must be approved by an administrator before adding products.");
                listProducts(req, resp, userId);
                return;
            }
            req.getRequestDispatcher("/WEB-INF/views/vendor/product-form.jsp").forward(req, resp);
            return;
        }

        if ("edit".equalsIgnoreCase(action)) {
            Long productId = ValidationUtil.parseId(req.getParameter("id"));
            try {
                Product product = productService.getOwnedProduct(userId, isAdmin, productId);
                req.setAttribute("product", product);
                req.getRequestDispatcher("/WEB-INF/views/vendor/product-form.jsp").forward(req, resp);
                return;
            } catch (RuntimeException e) {
                req.setAttribute("error", e.getMessage());
            }
        }

        listProducts(req, resp, userId);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Long userId = (Long) session.getAttribute("userId");
        boolean isAdmin = SecurityUtil.ROLE_ADMIN.equals(session.getAttribute("role"));

        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session. Please try again.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            listProducts(req, resp, userId);
            return;
        }

        String action = req.getParameter("action");
        try {
            if ("delete".equalsIgnoreCase(action)) {
                Long productId = ValidationUtil.parseId(req.getParameter("productId"));
                productService.deleteProduct(userId, isAdmin, productId);
                CsrfUtil.rotateToken(req);
                req.setAttribute("success", "Product deleted successfully.");
                listProducts(req, resp, userId);
                return;
            }
            if ("stock".equalsIgnoreCase(action)) {
                Long productId = ValidationUtil.parseId(req.getParameter("productId"));
                int stock = ValidationUtil.requireNonNegativeInt(req.getParameter("stockQuantity"), "Stock quantity");
                productService.updateStock(userId, isAdmin, productId, stock);
                CsrfUtil.rotateToken(req);
                req.setAttribute("success", "Inventory stock updated.");
                listProducts(req, resp, userId);
                return;
            }

            Long productId = ValidationUtil.parseId(req.getParameter("productId"));
            String productName = req.getParameter("productName");
            String description = req.getParameter("description");
            String category = req.getParameter("category");
            String ecosystemSection = req.getParameter("ecosystemSection");
            BigDecimal price = ValidationUtil.requirePositiveAmount(req.getParameter("price"), "Price");
            String rawDiscount = req.getParameter("discountPercent");
            BigDecimal discount = (rawDiscount == null || rawDiscount.isBlank())
                    ? BigDecimal.ZERO
                    : new BigDecimal(rawDiscount.trim());
            int stock = ValidationUtil.requireNonNegativeInt(req.getParameter("stockQuantity"), "Stock quantity");
            String unitLabel = req.getParameter("unitLabel");
            boolean active = "true".equalsIgnoreCase(req.getParameter("active"))
                    || "on".equalsIgnoreCase(req.getParameter("active"));

            List<String> uploadedImages = new ArrayList<>();
            for (Part part : req.getParts()) {
                if ("images".equals(part.getName()) && part.getSize() > 0) {
                    String stored = FileStorageUtil.saveProductImage(part);
                    if (stored != null) {
                        uploadedImages.add(stored);
                    }
                }
            }

            if (productId == null) {
                productService.createProduct(userId, productName, description, category, ecosystemSection,
                        price, discount, stock, unitLabel, active, uploadedImages);
                req.setAttribute("success", "Product published successfully.");
            } else {
                productService.updateProduct(userId, isAdmin, productId, productName, description, category,
                        ecosystemSection, price, discount, stock, unitLabel, active, uploadedImages);
                req.setAttribute("success", "Product updated successfully.");
            }
            CsrfUtil.rotateToken(req);
            listProducts(req, resp, userId);
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
            if ("save".equalsIgnoreCase(action) || action == null) {
                req.setAttribute("business", vendorService.getPrimaryBusinessForOwner(userId));
                req.setAttribute("categories", productService.listActiveCategories());
                Long productId = ValidationUtil.parseId(req.getParameter("productId"));
                if (productId != null) {
                    try {
                        req.setAttribute("product", productService.getOwnedProduct(userId, isAdmin, productId));
                    } catch (RuntimeException ignored) {
                    }
                }
                req.getRequestDispatcher("/WEB-INF/views/vendor/product-form.jsp").forward(req, resp);
                return;
            }
            listProducts(req, resp, userId);
        }
    }

    private void listProducts(HttpServletRequest req, HttpServletResponse resp, Long userId)
            throws ServletException, IOException {
        req.setAttribute("business", vendorService.getPrimaryBusinessForOwner(userId));
        req.setAttribute("products", productService.listVendorProducts(userId));
        req.getRequestDispatcher("/WEB-INF/views/vendor/products.jsp").forward(req, resp);
    }
}
