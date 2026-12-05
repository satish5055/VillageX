package com.villagex.controller;

import com.villagex.service.VendorService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/vendors")
public class AdminVendorServlet extends HttpServlet {

    private final VendorService vendorService = new VendorService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        String statusFilter = req.getParameter("status");
        if (statusFilter == null || statusFilter.isBlank()) {
            statusFilter = "ALL";
        }
        req.setAttribute("statusFilter", statusFilter.toUpperCase());
        req.setAttribute("applications", vendorService.listApplications(statusFilter));
        req.setAttribute("businesses", vendorService.listBusinesses(statusFilter));
        req.getRequestDispatcher("/WEB-INF/views/admin/vendors.jsp").forward(req, resp);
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

        Long adminId = (Long) req.getSession(false).getAttribute("userId");
        String action = req.getParameter("action");
        String remarks = req.getParameter("remarks");
        Long applicationId = ValidationUtil.parseId(req.getParameter("applicationId"));
        Long businessId = ValidationUtil.parseId(req.getParameter("businessId"));

        boolean approve = "approve".equalsIgnoreCase(action);
        if (!approve && !"reject".equalsIgnoreCase(action)) {
            req.setAttribute("error", "Unsupported review action.");
            doGet(req, resp);
            return;
        }

        try {
            if (applicationId != null) {
                vendorService.reviewApplication(applicationId, adminId, approve, remarks);
            } else if (businessId != null) {
                vendorService.reviewBusinessDirectly(businessId, adminId, approve, remarks);
            } else {
                throw new IllegalArgumentException("Missing vendor application or business identifier.");
            }
            CsrfUtil.rotateToken(req);
            req.setAttribute("success", approve
                    ? "Vendor application approved successfully."
                    : "Vendor application rejected.");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
