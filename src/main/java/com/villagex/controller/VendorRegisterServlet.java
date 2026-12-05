package com.villagex.controller;

import com.villagex.service.VendorService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.FileStorageUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;

@WebServlet("/vendor-register")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class VendorRegisterServlet extends HttpServlet {

    private final VendorService vendorService = new VendorService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        req.getRequestDispatcher("/vendor-register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String ownerName = req.getParameter("ownerName");
        String mobileNumber = req.getParameter("mobileNumber");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String villageName = req.getParameter("villageName");
        String district = req.getParameter("district");
        String state = req.getParameter("state");
        String pincode = req.getParameter("pincode");
        String businessName = req.getParameter("businessName");
        String businessType = req.getParameter("businessType");
        String ecosystemCategory = req.getParameter("ecosystemCategory");
        String businessAddress = req.getParameter("businessAddress");
        String businessDescription = req.getParameter("businessDescription");

        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            preserveFormFields(req, ownerName, mobileNumber, email, villageName, district, state, pincode,
                    businessName, businessType, ecosystemCategory, businessAddress, businessDescription);
            req.setAttribute("error", "Invalid or expired form session. Please submit the form again.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/vendor-register.jsp").forward(req, resp);
            return;
        }

        try {
            String documentPath = null;
            Part docPart = req.getPart("businessDocument");
            if (docPart != null && docPart.getSize() > 0) {
                documentPath = FileStorageUtil.saveVendorDocument(docPart);
            }

            vendorService.registerVendor(
                    ownerName,
                    mobileNumber,
                    email,
                    password,
                    villageName,
                    district,
                    state,
                    pincode,
                    businessName,
                    businessType,
                    ecosystemCategory,
                    businessAddress,
                    businessDescription,
                    documentPath
            );
            CsrfUtil.rotateToken(req);
            resp.sendRedirect(req.getContextPath() + "/login?registered=vendor");
        } catch (IllegalArgumentException e) {
            preserveFormFields(req, ownerName, mobileNumber, email, villageName, district, state, pincode,
                    businessName, businessType, ecosystemCategory, businessAddress, businessDescription);
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/vendor-register.jsp").forward(req, resp);
        }
    }

    private static void preserveFormFields(
            HttpServletRequest req,
            String ownerName,
            String mobileNumber,
            String email,
            String villageName,
            String district,
            String state,
            String pincode,
            String businessName,
            String businessType,
            String ecosystemCategory,
            String businessAddress,
            String businessDescription
    ) {
        req.setAttribute("ownerName", trimOrEmpty(ownerName));
        req.setAttribute("mobileNumber", trimOrEmpty(mobileNumber));
        req.setAttribute("email", trimOrEmpty(email));
        req.setAttribute("villageName", trimOrEmpty(villageName));
        req.setAttribute("district", trimOrEmpty(district));
        req.setAttribute("state", trimOrEmpty(state));
        req.setAttribute("pincode", trimOrEmpty(pincode));
        req.setAttribute("businessName", trimOrEmpty(businessName));
        req.setAttribute("businessType", trimOrEmpty(businessType));
        req.setAttribute("ecosystemCategory", trimOrEmpty(ecosystemCategory));
        req.setAttribute("businessAddress", trimOrEmpty(businessAddress));
        req.setAttribute("businessDescription", trimOrEmpty(businessDescription));
    }

    private static String trimOrEmpty(String v) {
        return v == null ? "" : v.trim();
    }
}
