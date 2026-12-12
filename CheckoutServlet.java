package com.learn.ecommerce.servlet;

import com.learn.ecommerce.jdbc.dao.OrderDAO;
import com.learn.ecommerce.model.Cart;
import com.learn.ecommerce.model.CartItem;
import com.learn.ecommerce.model.Order;
import com.learn.ecommerce.model.OrderItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * CHECKOUT.   URL:  /checkout
 *
 *   GET  -> show the form (name, email, phone, address, city)
 *   POST -> validate the form, SAVE THE ORDER IN THE DATABASE,
 *           empty the cart, redirect to the "thank you" page.
 */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Cart cart = Cart.fromSession(request.getSession());
        if (cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }
        request.setAttribute("cart", cart);
        request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Cart cart = Cart.fromSession(request.getSession());
        if (cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        // 1. Read the form fields (the "name" attributes of the <input> tags).
        String name = RequestUtils.clean(request.getParameter("customerName"));
        String email = RequestUtils.clean(request.getParameter("email"));
        String phone = RequestUtils.clean(request.getParameter("phone"));
        String address = RequestUtils.clean(request.getParameter("address"));
        String city = RequestUtils.clean(request.getParameter("city"));

        // 2. Validate on the SERVER. (HTML "required" can be bypassed, so the
        //    server must always check again.)
        List<String> errors = new ArrayList<>();
        if (name.isEmpty())    errors.add("Please enter your name.");
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) errors.add("Please enter a valid email address.");
        if (!phone.matches("^[0-9+\\- ]{7,20}$")) errors.add("Please enter a valid phone number.");
        if (address.isEmpty()) errors.add("Please enter your address.");
        if (city.isEmpty())    errors.add("Please enter your city.");

        if (!errors.isEmpty()) {
            // Show the same form again with the error messages.
            // The JSP refills the inputs from ${param.xxx} so nothing is lost.
            request.setAttribute("errors", errors);
            request.setAttribute("cart", cart);
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
            return;
        }

        // 3. Build the Order object from the form + the cart.
        Order order = new Order();
        order.setCustomerName(name);
        order.setEmail(email);
        order.setPhone(phone);
        order.setAddress(address);
        order.setCity(city);
        order.setTotalAmount(cart.getTotal());

        for (CartItem cartItem : cart.getItems()) {
            OrderItem item = new OrderItem();
            item.setProductId(cartItem.getProduct().getId());
            item.setProductName(cartItem.getProduct().getName());
            item.setUnitPrice(cartItem.getProduct().getPrice());
            item.setQuantity(cartItem.getQuantity());
            item.setLineTotal(cartItem.getLineTotal());
            order.getItems().add(item);
        }

        // 4. Save to the database (orders + order_items in one transaction).
        int orderId;
        try {
            orderId = orderDAO.save(order);
        } catch (SQLException e) {
            throw new ServletException("Could not save the order", e);
        }

        // 5. Order is saved: empty the cart and show the confirmation page.
        cart.clear();
        response.sendRedirect(request.getContextPath() + "/order-success?id=" + orderId);
    }
}
