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
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

// 1. Get the user's input from the HTML page
		String gamerTag = request.getParameter("gamerTag");
		String password1 = request.getParameter("password1");
		String password2 = request.getParameter("password2");

// sends outputs back as HTML
		response.setContentType("text/html");
		PrintWriter out = response.getWriter();

// 2.	Validate inputs 
		if (gamerTag == null || password1 == null || password2 == null ||
		// checks for spaces and blanks
				gamerTag.trim().isEmpty() || password1.trim().isEmpty() || password2.trim().isEmpty()) {
			out.println("<p>All fields are required. <a href='register.html'> Go back </a></p>");
			return;
		}

		if (!password1.equals(password2)) {
			out.println("<p>Passwords do not match. <a href='register.html'> Try again </a></p>");
			return;
		}

// 3. Connect to MYSQL database
		Connection connection = null;
		PreparedStatement insertPlayer = null;
		try {
// Load JDBC driver and connect
			Class.forName("com.mysql.cj.jdbc.Driver");
// Establish connection to database
			connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/Web_Development?serverTimezone=UTC",
					"root", "root");

// 4. 	Insert new player with 500 starting credits
			insertPlayer = connection
					.prepareStatement("INSERT INTO players (gamer_tag, password1, credits) VALUES (?, ? ,?)");
// Use PreparedStatement to prevent SQL injection attacks
			
			insertPlayer.setString(1, gamerTag);
			insertPlayer.setString(2, password1);
			insertPlayer.setInt(3, 500);

			int rows = insertPlayer.executeUpdate();
			insertPlayer.close();

// 5. Send back response to user
			if (rows > 0) {
				out.println("<h3>Registration Succesful!</h3>");
				out.println("<p>Welcome, " + gamerTag + "!</p>");
				out.println("<p>Registration credit rewarded.</p>");
				out.println("<p>500 credits added to account.</p>");
				out.println("<p><a href='login.html'> Login Now</a></p>");
			} else {
				out.println("<p>Registration failed. Please try again.</p>");
			}
		} catch (SQLException | ClassNotFoundException e) {
			e.printStackTrace(out);
		} finally {
			try {
				if (insertPlayer != null)insertPlayer.close();
				if (connection != null) connection.close();
			} catch (SQLException e) {
				e.printStackTrace(out);
			}
		}
	}
}
