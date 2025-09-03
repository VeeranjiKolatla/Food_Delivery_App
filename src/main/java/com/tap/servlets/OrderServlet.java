package com.tap.servlets;

import java.io.IOException;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.tap.daoimpl.OrderItemDAOImpl;
import com.tap.daoimpl.OrdersDAOImpl;
import com.tap.model.Order;
import com.tap.model.OrderItem;
import com.tap.model.User;
import com.tap.utility.Cart;
import com.tap.utility.CartItem;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {

    private String paymentMode = null;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Get existing session (don't create new)
        HttpSession session = req.getSession(false);

        // Check if user is logged in
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect("SignIn.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        Cart cart = (Cart) session.getAttribute("cart");

        // Check if cart exists and is not empty
        if (cart == null || cart.getItems().isEmpty()) {
            resp.sendRedirect("Cart.jsp");
            return;
        }

        // Get payment method
        String payment = req.getParameter("payment");
        if (payment != null) {
            paymentMode = payment;
        }

        // Create and save order
        Order order = new Order(
                user.getUserId(),
                cart.getRestaurantId(),
                null,
                cart.getTotalPrice(),
                "pending",
                paymentMode
        );

        OrdersDAOImpl orderDao = new OrdersDAOImpl();
        int orderId = orderDao.addOrder(order);

        // Save order items
        if (orderId > 0) {
            Map<Integer, CartItem> items = cart.getItems();
            for (Map.Entry<Integer, CartItem> entry : items.entrySet()) {
                CartItem cartItem = entry.getValue();
                int itemId = cartItem.getItemId();
                int quantity = cartItem.getQuantity();
                int totalPrice = cartItem.getPrice() * quantity;

                OrderItem orderItem = new OrderItem(orderId, itemId, quantity, totalPrice);
                OrderItemDAOImpl orderItemDAO = new OrderItemDAOImpl();
                orderItemDAO.addOrderItem(orderItem);
            }
        }

        // Save orderId in session
        session.setAttribute("orderId", orderId);

        // Forward to confirmation page
        req.getRequestDispatcher("OrderConfirmation.jsp").forward(req, resp);
    }
}
