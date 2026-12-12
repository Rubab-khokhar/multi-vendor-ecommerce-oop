package com.learn.ecommerce.servlet;

import com.learn.ecommerce.jdbc.dao.ProductDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * HOME PAGE: shows all products.
 *
 * MVC flow (Model - View - Controller), used by every servlet in this project:
 *
 *   Browser --GET /--> ProductListServlet  (Controller: Java code)
 *                         | asks ProductDAO for data (Model)
 *                         | request.setAttribute("products", list)
 *                         v forward
 *                      products.jsp        (View: HTML)
 *                         | reads ${products} and builds the HTML
 *                         v
 *   Browser <--------- HTML page
 *
 * @WebServlet tells Tomcat which URLs this servlet handles.
 *   ""          = exactly the root  http://localhost:8080/
 *   "/products" = http://localhost:8080/products
 */
@WebServlet(urlPatterns = {"", "/products"})
public class ProductListServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    /** doGet() runs for GET requests (typing a URL, clicking a link). */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("products", productDAO.findAll());
        } catch (SQLException e) {
            throw new ServletException("Could not load products", e);
        }

        // JSPs are inside WEB-INF so the browser cannot open them directly;
        // only servlets can forward to them. This forces the MVC flow.
        request.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(request, response);
    }
}
