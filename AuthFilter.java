package com.shop.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * AuthFilter intercepts every request and enforces login/admin rules:
 *   - /login, /register  → always accessible
 *   - /admin/*           → must be logged in AND isAdmin == true
 *   - everything else    → must be logged in
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri        = req.getRequestURI();
        String contextPath = req.getContextPath();

        // Always allow static resources and public pages
        if (uri.startsWith(contextPath + "/css/")
                || uri.startsWith(contextPath + "/js/")
                || uri.startsWith(contextPath + "/images/")
                || uri.equals(contextPath + "/login")
                || uri.equals(contextPath + "/register")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session   = req.getSession(false);
        boolean     loggedIn  = (session != null && session.getAttribute("loggedUser") != null);
        boolean     isAdmin   = loggedIn && Boolean.TRUE.equals(session.getAttribute("isAdmin"));

        // Admin-only area
        if (uri.startsWith(contextPath + "/admin/")) {
            if (!isAdmin) {
                resp.sendRedirect(contextPath + "/login");
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        // General protected area
        if (!loggedIn) {
            resp.sendRedirect(contextPath + "/login");
            return;
        }

        chain.doFilter(request, response);
    }
}
