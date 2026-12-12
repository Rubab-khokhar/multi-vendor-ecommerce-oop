package com.learn.ecommerce.servlet;

import com.learn.ecommerce.jdbc.dao.OrderDAO;
import com.learn.ecommerce.model.Order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * "THANK YOU" PAGE.   URL:  /order-success?id=5
 *
 * The order is loaded back FROM THE DATABASE (not from the cart), which
 * proves that it really was saved.
 */
@WebServlet("/order-success")
public class OrderSuccessServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = RequestUtils.parseInt(request.getParameter("id"), -1);

        Order order;
        try {
            order = orderDAO.findById(id);
        } catch (SQLException e) {
            throw new ServletException("Could not load the order", e);
        }

        if (order == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
            return;
        }

        request.setAttribute("order", order);
        request.getRequestDispatcher("/WEB-INF/views/order-success.jsp").forward(request, response);
    }
}
