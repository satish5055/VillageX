package com.villagex.controller;

import com.villagex.dao.VillageDAO;
import com.villagex.model.User;
import com.villagex.service.AuthService;
import com.villagex.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final AuthService auth = new AuthService();
    private final VillageDAO villageDAO = new VillageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        User user = auth.findById(userId);
        req.setAttribute("userAccount", user);
        req.setAttribute("villages", villageDAO.findActive());
        req.getRequestDispatcher("/WEB-INF/views/account/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Long userId = (Long) session.getAttribute("userId");

        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session. Please try again.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            doGet(req, resp);
            return;
        }

        String fullName = req.getParameter("fullName");
        String mobileNumber = req.getParameter("mobileNumber");
        String villageName = req.getParameter("villageName");
        String district = req.getParameter("district");
        String state = req.getParameter("state");
        String pincode = req.getParameter("pincode");

        try {
            User updated = auth.updateProfile(userId, fullName, mobileNumber, villageName, district, state, pincode);
            session.setAttribute("userName", updated.getFullName());
            CsrfUtil.rotateToken(req);
            req.setAttribute("success", "Profile updated successfully.");
            req.setAttribute("userAccount", updated);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("userAccount", auth.findById(userId));
        }
        req.setAttribute("villages", villageDAO.findActive());
        req.getRequestDispatcher("/WEB-INF/views/account/profile.jsp").forward(req, resp);
    }
}
