package com.villagex.controller;

import com.villagex.service.EcosystemService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(urlPatterns = {"/ecosystem/jobs", "/customer/jobs", "/vendor/jobs"})
public class JobsSkillsServlet extends HttpServlet {

    private final EcosystemService ecosystemService = new EcosystemService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        String path = req.getServletPath();
        HttpSession session = req.getSession(false);

        if ("/customer/jobs".equals(path)) {
            Long userId = (Long) session.getAttribute("userId");
            req.setAttribute("applications", ecosystemService.listApplicantApplications(userId));
            req.getRequestDispatcher("/WEB-INF/views/customer/jobs.jsp").forward(req, resp);
            return;
        }
        if ("/vendor/jobs".equals(path)) {
            Long userId = (Long) session.getAttribute("userId");
            req.setAttribute("applications", ecosystemService.listPosterApplications(userId));
            req.getRequestDispatcher("/WEB-INF/views/vendor/jobs.jsp").forward(req, resp);
            return;
        }

        String jobType = req.getParameter("type");
        req.setAttribute("selectedType", jobType != null ? jobType.trim().toUpperCase() : "ALL");
        req.setAttribute("jobs", ecosystemService.listActiveJobs(jobType));
        req.getRequestDispatcher("/WEB-INF/views/ecosystem/jobs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            doGet(req, resp);
            return;
        }

        boolean isAdmin = SecurityUtil.ROLE_ADMIN.equals(session.getAttribute("role"));
        String action = req.getParameter("action");

        try {
            if ("create_job".equalsIgnoreCase(action)) {
                int openings = ValidationUtil.requireNonNegativeInt(req.getParameter("openings"), "Openings");
                ecosystemService.createJob(
                        userId,
                        req.getParameter("title"),
                        req.getParameter("jobType"),
                        req.getParameter("skillCategory"),
                        req.getParameter("description"),
                        req.getParameter("compensation"),
                        openings,
                        req.getParameter("villageName"),
                        req.getParameter("district"),
                        req.getParameter("state")
                );
                req.setAttribute("success", "Job / training opportunity published.");
            } else if ("app_status".equalsIgnoreCase(action)) {
                Long appId = ValidationUtil.parseId(req.getParameter("applicationId"));
                ecosystemService.updateJobApplicationStatus(userId, isAdmin, appId, req.getParameter("status"));
                req.setAttribute("success", "Application status updated.");
            } else {
                Long jobId = ValidationUtil.parseId(req.getParameter("jobId"));
                ecosystemService.applyForJob(
                        userId,
                        jobId,
                        req.getParameter("applicantPhone"),
                        req.getParameter("skillsSummary"),
                        req.getParameter("coverNote")
                );
                CsrfUtil.rotateToken(req);
                resp.sendRedirect(req.getContextPath() + "/customer/jobs?applied=1");
                return;
            }
            CsrfUtil.rotateToken(req);
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
