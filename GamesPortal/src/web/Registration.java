package web;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Registration extends HttpServlet {
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws 
	ServletException, IOException{
		
// 1. Get the user's input from the HTML page
		String gamerTag = request.getParameter("gamerTag");
		String password1 = request.getParameter("password1");
		String password2 = request.getParameter("password2");
		
		// sends outputs back as HTML
		response.serContentType("text/html");
		PrintWriter out = response.getWriter();
		
// 2.	Validate inputs 
	if (gamerTag == null || password1 == null || password2 == null
			// checks for spaces and blanks	
			gamerTag.trim().isEmpty() || password1.trim().isEmpty() || password2.trim().isEmpty()) {
		out.println("<p>All fields are required. <a href='register.html'> Go back </a></p>");
		return;
	}
}
