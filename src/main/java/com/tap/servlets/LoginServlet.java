package com.tap.servlets;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.tap.dao.UserDAO;
import com.tap.daoimpl.UserDAOImpl;
import com.tap.model.User;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    static int count = 3;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        System.out.println("Login attempt for email: " + email);
        HttpSession session = req.getSession();
        UserDAO userDAO = new UserDAOImpl();

        User user = userDAO.getUserByEmail(email);

        if (user == null) {
            // No signup — just go to home
            resp.sendRedirect("home");
            return;
        }

        if (password.equals(user.getPassword())) {
            count = 3; // reset attempt count
            session.setAttribute("user", user);
            resp.sendRedirect("home");
        } else {
            count--;
            if (count < 1) {
                req.getRequestDispatcher("block.jsp").forward(req, resp);
            } else {
                resp.setContentType("text/html");
                PrintWriter out = resp.getWriter();
                out.print("<h1 style='color:#FF0000;'> Wrong password. " + count + " attempts left</h1>");
                RequestDispatcher dispatcher = req.getRequestDispatcher("SignIn.jsp");
                dispatcher.include(req, resp);
            }
        }
    }
}
