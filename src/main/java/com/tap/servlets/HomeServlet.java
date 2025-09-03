package com.tap.servlets;

import java.io.IOException;
import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.tap.daoimpl.RestaurantDAOImpl;
import com.tap.model.Restaurant;

@WebServlet("/home")
public class HomeServlet extends HttpServlet
{
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

		
		RestaurantDAOImpl restaurantDAO=new RestaurantDAOImpl();
		List<Restaurant> allRestaurants=restaurantDAO.getAllRestaurants();
		req.setAttribute("restaurants", allRestaurants);
		
		RequestDispatcher rd=req.getRequestDispatcher("HomePage.jsp");
		rd.forward(req, resp);
		
		
		
	}
}
