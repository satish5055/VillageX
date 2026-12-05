package com.villagex.controller;

import com.villagex.model.Business;
import com.villagex.service.VendorService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.FileStorageUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;

@WebServlet("/vendor/profile")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class VendorProfileServlet extends HttpServlet {

    private final VendorService vendorService = new VendorService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        Business business = vendorService.getPrimaryBusinessForOwner(userId);
        req.setAttribute("business", business);
        req.getRequestDispatcher("/WEB-INF/views/vendor/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session. Please try again.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            doGet(req, resp);
            return;
        }

        Long businessId = ValidationUtil.parseId(req.getParameter("businessId"));
        String businessName = req.getParameter("businessName");
        String businessType = req.getParameter("businessType");
        String ecosystemCategory = req.getParameter("ecosystemCategory");
        String contactPhone = req.getParameter("contactPhone");
        String villageName = req.getParameter("villageName");
        String district = req.getParameter("district");
        String state = req.getParameter("state");
        String pincode = req.getParameter("pincode");
        String businessAddress = req.getParameter("businessAddress");
        String description = req.getParameter("description");
        boolean resubmit = "true".equalsIgnoreCase(req.getParameter("resubmit"));

        try {
            String newDocPath = null;
            Part docPart = req.getPart("businessDocument");
            if (docPart != null && docPart.getSize() > 0) {
                newDocPath = FileStorageUtil.saveVendorDocument(docPart);
            }

            Business updated = vendorService.updateBusinessProfile(
                    userId,
                    businessId,
                    businessName,
                    businessType,
                    ecosystemCategory,
                    contactPhone,
                    villageName,
                    district,
                    state,
                    pincode,
                    businessAddress,
                    description,
                    newDocPath,
                    resubmit
            );
            CsrfUtil.rotateToken(req);
            req.setAttribute("success", resubmit
                    ? "Business profile updated and resubmitted for admin verification."
                    : "Business profile updated successfully.");
            req.setAttribute("business", updated);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("business", vendorService.getPrimaryBusinessForOwner(userId));
        }
        req.getRequestDispatcher("/WEB-INF/views/vendor/profile.jsp").forward(req, resp);
    }
}
