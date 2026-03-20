package com.shop.servlet;

import com.shop.dao.ProductDAO;
import com.shop.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isAdmin(req)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        String action = req.getParameter("action");

        if ("edit".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            req.setAttribute("product", productDAO.findById(id));
            req.getRequestDispatcher("/WEB-INF/views/admin/editProduct.jsp").forward(req, resp);

        } else if ("delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            productDAO.delete(id);
            resp.sendRedirect(req.getContextPath() + "/admin/products");

        } else {
            List<Product> products = productDAO.findAll();
            req.setAttribute("products", products);
            req.getRequestDispatcher("/WEB-INF/views/admin/manageProducts.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isAdmin(req)) { resp.sendRedirect(req.getContextPath() + "/login"); return; }

        String action = req.getParameter("action");

        if ("add".equals(action)) {
            Product p = buildProduct(req, new Product());
            productDAO.save(p);

        } else if ("update".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            Product p = productDAO.findById(id);
            buildProduct(req, p);
            productDAO.update(p);
        }

        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }

    private Product buildProduct(HttpServletRequest req, Product p) {
        p.setName(req.getParameter("name").trim());
        p.setDescription(req.getParameter("description").trim());
        p.setPrice(Double.parseDouble(req.getParameter("price")));
        p.setStock(Integer.parseInt(req.getParameter("stock")));
        p.setImageUrl(req.getParameter("imageUrl").trim());
        return p;
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null && Boolean.TRUE.equals(s.getAttribute("isAdmin"));
    }
}
