package com.learn.ecommerce.servlet;

import com.learn.ecommerce.jdbc.dao.ProductDAO;
import com.learn.ecommerce.model.Cart;
import com.learn.ecommerce.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * SHOPPING CART.   URL:  /cart
 *
 *   GET  /cart                               -> show the cart page
 *   POST /cart  action=add    productId, quantity
 *   POST /cart  action=update productId, quantity
 *   POST /cart  action=remove productId
 *
 * GET vs POST:
 *   GET  = only READ something (safe to refresh, can be bookmarked)
 *   POST = CHANGE something (forms that add/update/delete)
 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Make sure a cart exists so the JSP can always use ${cart}.
        request.setAttribute("cart", Cart.fromSession(request.getSession()));
        request.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Cart cart = Cart.fromSession(request.getSession());
        String action = RequestUtils.clean(request.getParameter("action"));
        int productId = RequestUtils.parseInt(request.getParameter("productId"), -1);
        int quantity = RequestUtils.parseInt(request.getParameter("quantity"), 1);

        switch (action) {
            case "add":
                try {
                    Product product = productDAO.findById(productId);
                    if (product != null && quantity > 0) {
                        cart.add(product, quantity);
                    }
                } catch (SQLException e) {
                    throw new ServletException("Could not add product to cart", e);
                }
                break;
            case "update":
                cart.update(productId, quantity);
                break;
            case "remove":
                cart.remove(productId);
                break;
            default:
                // unknown action: ignore
        }

        // POST-REDIRECT-GET pattern:
        // after a POST we send the browser to a GET page. If the user presses
        // F5 (refresh) the form is NOT submitted a second time.
        response.sendRedirect(request.getContextPath() + "/cart");
    }
}
