package com.villagex.controller;

import com.villagex.service.OrderService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/customer/addresses")
public class AddressServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        req.setAttribute("addresses", orderService.listAddresses(userId));
        req.getRequestDispatcher("/WEB-INF/views/customer/addresses.jsp").forward(req, resp);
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
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        String action = req.getParameter("action");

        try {
            if ("delete".equalsIgnoreCase(action)) {
                Long addressId = ValidationUtil.parseId(req.getParameter("addressId"));
                orderService.deleteAddress(userId, addressId);
                req.setAttribute("success", "Delivery address deleted.");
            } else {
                orderService.saveAddress(
                        userId,
                        req.getParameter("recipientName"),
                        req.getParameter("phone"),
                        req.getParameter("addressLine1"),
                        req.getParameter("addressLine2"),
                        req.getParameter("villageName"),
                        req.getParameter("district"),
                        req.getParameter("state"),
                        req.getParameter("pincode"),
                        "true".equalsIgnoreCase(req.getParameter("defaultAddress"))
                                || "on".equalsIgnoreCase(req.getParameter("defaultAddress"))
                );
                req.setAttribute("success", "Delivery address saved.");
            }
            CsrfUtil.rotateToken(req);
            String redirect = req.getParameter("redirect");
            if ("checkout".equalsIgnoreCase(redirect)) {
                resp.sendRedirect(req.getContextPath() + "/customer/checkout");
                return;
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
