package com.shop.servlet;

import com.shop.dao.OrderDAO;
import com.shop.dao.ProductDAO;
import com.shop.model.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {

    private final OrderDAO   orderDAO   = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    /** View order history */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isLoggedIn(req)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        int userId = (int) req.getSession().getAttribute("userId");
        List<Order> orders = orderDAO.findByUserId(userId);
        req.setAttribute("orders", orders);
        req.getRequestDispatcher("/WEB-INF/views/orders.jsp").forward(req, resp);
    }

    /** Place a new order from cart */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isLoggedIn(req)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        HttpSession session = req.getSession();
        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }

        User user = (User) session.getAttribute("loggedUser");
        double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();

        Order order = new Order(user, total);
        List<OrderItem> items = new ArrayList<>();

        for (CartItem ci : cart) {
            OrderItem oi = new OrderItem(order, ci.getProduct(), ci.getQuantity(), ci.getProduct().getPrice());
            items.add(oi);

            // Reduce stock
            Product p = productDAO.findById(ci.getProduct().getId());
            p.setStock(p.getStock() - ci.getQuantity());
            productDAO.update(p);
        }

        order.setItems(items);
        orderDAO.save(order);

        // Clear cart
        session.setAttribute("cart", new ArrayList<>());

        resp.sendRedirect(req.getContextPath() + "/order?placed=true");
    }

    private boolean isLoggedIn(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null && s.getAttribute("loggedUser") != null;
    }
}
