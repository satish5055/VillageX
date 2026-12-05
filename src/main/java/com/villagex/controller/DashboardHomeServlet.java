package com.villagex.controller;

import com.villagex.dao.AddressDAO;
import com.villagex.dao.BusinessDAO;
import com.villagex.dao.CartDAO;
import com.villagex.dao.NotificationDAO;
import com.villagex.dao.OrderDAO;
import com.villagex.dao.ProductDAO;
import com.villagex.dao.ReviewDAO;
import com.villagex.dao.UserDAO;
import com.villagex.dao.WishlistDAO;
import com.villagex.model.Business;
import com.villagex.model.CustomerOrder;
import com.villagex.model.User;
import com.villagex.util.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(urlPatterns = {
        "/customer/dashboard",
        "/vendor/dashboard",
        "/admin/dashboard"
})
public class DashboardHomeServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final BusinessDAO businessDAO = new BusinessDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final WishlistDAO wishlistDAO = new WishlistDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final AddressDAO addressDAO = new AddressDAO();
    private final CartDAO cartDAO = new CartDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long userId = (Long) req.getSession(false).getAttribute("userId");
        User currentUser = userDAO.findById(userId);
        req.setAttribute("userAccount", currentUser);

        String path = req.getServletPath();
        if ("/vendor/dashboard".equals(path)) {
            List<Business> businesses = businessDAO.findByOwnerId(userId);
            Business primary = businesses.isEmpty() ? null : businesses.get(0);
            req.setAttribute("businesses", businesses);
            req.setAttribute("primaryBusiness", primary);
            if (primary != null) {
                List<CustomerOrder> orders = orderDAO.findByBusinessId(primary.getBusinessId());
                BigDecimal earnings = BigDecimal.ZERO;
                long pendingOrders = 0;
                long deliveredOrders = 0;
                long activeOrders = 0;
                for (CustomerOrder o : orders) {
                    if (!"CANCELLED".equalsIgnoreCase(o.getOrderStatus())
                            && !"RETURNED".equalsIgnoreCase(o.getOrderStatus())) {
                        earnings = earnings.add(o.getTotalAmount());
                    }
                    if ("PLACED".equalsIgnoreCase(o.getOrderStatus()) || "CONFIRMED".equalsIgnoreCase(o.getOrderStatus())) {
                        pendingOrders++;
                    } else if ("DELIVERED".equalsIgnoreCase(o.getOrderStatus())) {
                        deliveredOrders++;
                    } else if (!"CANCELLED".equalsIgnoreCase(o.getOrderStatus()) && !"RETURNED".equalsIgnoreCase(o.getOrderStatus())) {
                        activeOrders++;
                    }
                }
                req.setAttribute("totalProducts", productDAO.findByBusinessId(primary.getBusinessId()).size());
                req.setAttribute("lowStockCount", productDAO.countLowStockByBusiness(primary.getBusinessId(), 5));
                req.setAttribute("totalVendorOrders", orders.size());
                req.setAttribute("pendingVendorOrders", pendingOrders);
                req.setAttribute("activeVendorOrders", activeOrders);
                req.setAttribute("deliveredVendorOrders", deliveredOrders);
                req.setAttribute("totalEarnings", earnings);
                req.setAttribute("recentOrders", orders.size() > 5 ? orders.subList(0, 5) : orders);
                req.setAttribute("recentReviews", reviewDAO.findByBusinessId(primary.getBusinessId(), 5));
            } else {
                req.setAttribute("totalProducts", 0);
                req.setAttribute("lowStockCount", 0L);
                req.setAttribute("totalVendorOrders", 0);
                req.setAttribute("pendingVendorOrders", 0L);
                req.setAttribute("activeVendorOrders", 0L);
                req.setAttribute("deliveredVendorOrders", 0L);
                req.setAttribute("totalEarnings", BigDecimal.ZERO);
                req.setAttribute("recentOrders", List.of());
                req.setAttribute("recentReviews", List.of());
            }
            req.getRequestDispatcher("/WEB-INF/views/vendor/dashboard.jsp").forward(req, resp);
            return;
        }

        if ("/admin/dashboard".equals(path)) {
            req.setAttribute("totalCustomers", userDAO.countByRole(SecurityUtil.ROLE_CUSTOMER));
            req.setAttribute("totalVendors", userDAO.countByRole(SecurityUtil.ROLE_VENDOR));
            req.setAttribute("pendingVendors", businessDAO.countByStatus("PENDING"));
            req.setAttribute("approvedVendors", businessDAO.countByStatus("APPROVED"));
            req.setAttribute("totalProducts", productDAO.countAll());
            req.setAttribute("totalOrders", orderDAO.countAll());
            req.setAttribute("totalSales", orderDAO.sumNonCancelledSales());
            req.setAttribute("pendingOrders", orderDAO.countPending());
            req.setAttribute("totalDeliveryPartners", userDAO.countByRole(SecurityUtil.ROLE_DELIVERY_PARTNER));
            req.setAttribute("recentActivity", notificationDAO.findRecent(8));
            req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
            return;
        }

        // Customer Dashboard
        List<CustomerOrder> customerOrders = orderDAO.findByCustomerId(userId);
        req.setAttribute("ordersCount", customerOrders.size());
        req.setAttribute("recentOrders", customerOrders.size() > 5 ? customerOrders.subList(0, 5) : customerOrders);
        req.setAttribute("wishlistCount", wishlistDAO.countByCustomerId(userId));
        req.setAttribute("addressesCount", addressDAO.findByCustomerId(userId).size());
        req.setAttribute("cartCount", cartDAO.countItems(userId));
        req.setAttribute("notifications", notificationDAO.findByUserId(userId, 5));
        req.getRequestDispatcher("/WEB-INF/views/customer/dashboard.jsp").forward(req, resp);
    }
}
