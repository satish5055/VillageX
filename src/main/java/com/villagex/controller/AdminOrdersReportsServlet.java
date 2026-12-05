package com.villagex.controller;

import com.villagex.dao.BusinessDAO;
import com.villagex.dao.NotificationDAO;
import com.villagex.dao.OrderDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.UserDAO;
import com.villagex.model.CustomerOrder;
import com.villagex.service.OrderService;
import com.villagex.util.CsrfUtil;
import com.villagex.util.SecurityUtil;
import com.villagex.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(urlPatterns = {"/admin/orders", "/admin/reports"})
public class AdminOrdersReportsServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderService orderService = new OrderService();
    private final UserDAO userDAO = new UserDAO();
    private final BusinessDAO businessDAO = new BusinessDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.ensureToken(req);
        List<CustomerOrder> allOrders = orderDAO.findAll();
        req.setAttribute("orders", allOrders);

        if ("/admin/reports".equals(req.getServletPath())) {
            Map<String, Long> statusBreakdown = new LinkedHashMap<>();
            for (String s : OrderService.VALID_ORDER_STATUSES) {
                statusBreakdown.put(s, 0L);
            }
            for (CustomerOrder o : allOrders) {
                statusBreakdown.merge(o.getOrderStatus(), 1L, Long::sum);
            }
            req.setAttribute("statusBreakdown", statusBreakdown);
            req.setAttribute("totalCustomers", userDAO.countByRole(SecurityUtil.ROLE_CUSTOMER));
            req.setAttribute("totalVendors", userDAO.countByRole(SecurityUtil.ROLE_VENDOR));
            req.setAttribute("approvedVendors", businessDAO.countByStatus("APPROVED"));
            req.setAttribute("totalProducts", productDAO.countAll());
            req.setAttribute("totalSales", orderDAO.sumNonCancelledSales());
            req.setAttribute("recentActivity", notificationDAO.findRecent(20));
            req.getRequestDispatcher("/WEB-INF/views/admin/reports.jsp").forward(req, resp);
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.rotateToken(req);
            req.setAttribute("error", "Invalid or expired form session.");
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            doGet(req, resp);
            return;
        }
        Long adminId = (Long) req.getSession(false).getAttribute("userId");
        Long orderId = ValidationUtil.parseId(req.getParameter("orderId"));
        String status = req.getParameter("orderStatus");

        try {
            CustomerOrder updated = orderService.updateOrderStatus(adminId, true, orderId, status);
            notificationDAO.record(
                    updated.getCustomer(),
                    "ORDER_STATUS",
                    "Order " + updated.getOrderNumber() + " updated",
                    "Administrator updated order status to " + updated.getOrderStatus()
            );
            CsrfUtil.rotateToken(req);
            req.setAttribute("success", "Order status updated to " + status + ".");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
        }
        doGet(req, resp);
    }
}
