package com.learn.ecommerce.servlet;

import com.learn.ecommerce.jdbc.dao.ProductDAO;
import com.learn.ecommerce.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * PRODUCT PAGE: shows one product.   URL:  /product?id=3
 *
 * "?id=3" is a "query parameter". We read it with request.getParameter("id").
 * Parameters always arrive as Strings, so we convert to int ourselves.
 */
@WebServlet("/product")
public class ProductDetailServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = RequestUtils.parseInt(request.getParameter("id"), -1);

        Product product;
        try {
            product = productDAO.findById(id);
        } catch (SQLException e) {
            throw new ServletException("Could not load product", e);
        }

        if (product == null) {
            // HTTP status 404 = "Not Found". web.xml maps it to our error page.
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product not found");
            return;
        }

        request.setAttribute("product", product);
        request.getRequestDispatcher("/WEB-INF/views/product.jsp").forward(request, response);
    }
}
