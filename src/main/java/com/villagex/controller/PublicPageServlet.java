package com.villagex.controller;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.EcosystemDAO;
import com.villagex.dao.NotificationDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.VillageDAO;
import com.villagex.model.User;
import com.villagex.service.EmailService;
import com.villagex.util.ConfigUtil;
import com.villagex.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(urlPatterns = {"/about", "/contact"})
public class PublicPageServlet extends HttpServlet {

    private final VillageDAO villageDAO = new VillageDAO();
    private final BusinessDAO businessDAO = new BusinessDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final EcosystemDAO ecosystemDAO = new EcosystemDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final UserDAO userDAO = new UserDAO();
    private final EmailService emailService = new EmailService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        String path = req.getServletPath();
        if ("/contact".equals(path)) {
            req.setAttribute("smtpConfigured", emailService.isConfigured());
            req.getRequestDispatcher("/WEB-INF/views/public/contact.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("statVillages", villageDAO.findActive().size());
        req.setAttribute("statBusinesses", businessDAO.countByStatus("APPROVED"));
        req.setAttribute("statProducts", productDAO.countMarketplace(null, null, null, null));
        req.setAttribute("statServices", ecosystemDAO.findActiveServices(null).size());
        req.getRequestDispatcher("/WEB-INF/views/public/about.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!"/contact".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session. Please reload and try again.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            doGet(req, resp);
            return;
        }

        String name = trim(req.getParameter("name"), 100);
        String email = trim(req.getParameter("email"), 150);
        String subject = trim(req.getParameter("subject"), 150);
        String message = trim(req.getParameter("message"), 1500);

        if (name.isBlank() || email.isBlank() || !email.contains("@") || subject.isBlank() || message.isBlank()) {
            req.setAttribute("error", "Please fill in your name, a valid email address, subject, and message.");
            req.setAttribute("formName", name);
            req.setAttribute("formEmail", email);
            req.setAttribute("formSubject", subject);
            req.setAttribute("formMessage", message);
            doGet(req, resp);
            return;
        }

        User sender = null;
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") instanceof Long uid) {
            sender = userDAO.findById(uid);
        }

        String summary = String.format("From %s (%s): %s", name, email, message);
        if (summary.length() > 495) {
            summary = summary.substring(0, 492) + "...";
        }
        notificationDAO.record(sender, "CONTACT_INQUIRY", "Support Inquiry: " + subject, summary);

        String supportEmail = ConfigUtil.get("VILLAGEX_SMTP_USER", "");
        if (emailService.isConfigured() && !supportEmail.isBlank()) {
            EmailService.SendResult mailResult = emailService.sendEmail(
                    supportEmail,
                    "[VillageX Contact] " + subject,
                    "Sender: " + name + " <" + email + ">\n\n" + message
            );
            if (mailResult.sent()) {
                req.setAttribute("success", "Your message has been logged for VillageX Admin and emailed to support.");
            } else {
                req.setAttribute("success", "Your inquiry has been saved in the Admin queue (" + mailResult.message() + ").");
            }
        } else {
            req.setAttribute("success", "Your inquiry has been saved for the VillageX Admin team. (Email relay is inactive because SMTP credentials are not configured.)");
        }

        doGet(req, resp);
    }

    private static String trim(String val, int maxLen) {
        if (val == null) {
            return "";
        }
        String t = val.trim();
        return t.length() > maxLen ? t.substring(0, maxLen) : t;
    }
}
