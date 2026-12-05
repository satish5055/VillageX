package com.villagex.controller;

import com.villagex.service.DeliveryService;
import com.villagex.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/delivery-register")
public class DeliveryPartnerRegisterServlet extends HttpServlet {

    private final DeliveryService deliveryService = new DeliveryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        req.getRequestDispatcher("/delivery-register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session. Please try again.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/delivery-register.jsp").forward(req, resp);
            return;
        }
        try {
            deliveryService.registerDeliveryPartner(
                    req.getParameter("fullName"),
                    req.getParameter("mobileNumber"),
                    req.getParameter("email"),
                    req.getParameter("password"),
                    req.getParameter("villageName"),
                    req.getParameter("district"),
                    req.getParameter("state"),
                    req.getParameter("pincode"),
                    req.getParameter("vehicleType"),
                    req.getParameter("vehicleNumber"),
                    req.getParameter("licenseNumber")
            );
            CsrfUtil.rotateToken(req);
            resp.sendRedirect(req.getContextPath() + "/login?registered=delivery");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/delivery-register.jsp").forward(req, resp);
        }
    }
}
