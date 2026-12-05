package com.villagex.controller;

import com.villagex.dao.VillageDAO;
import com.villagex.service.AuthService;
import com.villagex.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final AuthService auth = new AuthService();
    private final VillageDAO villageDAO = new VillageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        req.setAttribute("villages", villageDAO.findActive());
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String mobileNumber = req.getParameter("mobileNumber");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String villageName = req.getParameter("villageName");
        String district = req.getParameter("district");
        String state = req.getParameter("state");
        String pincode = req.getParameter("pincode");

        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            preserveFields(req, fullName, email, mobileNumber, villageName, district, state, pincode);
            req.setAttribute("error", "Invalid or expired form session. Please submit the form again.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        if (confirmPassword != null && !confirmPassword.equals(password)) {
            preserveFields(req, fullName, email, mobileNumber, villageName, district, state, pincode);
            req.setAttribute("error", "Passwords do not match.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        try {
            auth.registerCustomer(fullName, email, mobileNumber, password, villageName, district, state, pincode);
            CsrfUtil.rotateToken(req);
            resp.sendRedirect(req.getContextPath() + "/login?registered=1");
        } catch (IllegalArgumentException e) {
            preserveFields(req, fullName, email, mobileNumber, villageName, district, state, pincode);
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
        }
    }

    private void preserveFields(
            HttpServletRequest req,
            String fullName,
            String email,
            String mobileNumber,
            String villageName,
            String district,
            String state,
            String pincode
    ) {
        req.setAttribute("fullName", fullName != null ? fullName.trim() : "");
        req.setAttribute("email", email != null ? email.trim() : "");
        req.setAttribute("mobileNumber", mobileNumber != null ? mobileNumber.trim() : "");
        req.setAttribute("villageName", villageName != null ? villageName.trim() : "");
        req.setAttribute("district", district != null ? district.trim() : "");
        req.setAttribute("state", state != null ? state.trim() : "");
        req.setAttribute("pincode", pincode != null ? pincode.trim() : "");
        req.setAttribute("villages", villageDAO.findActive());
    }
}
