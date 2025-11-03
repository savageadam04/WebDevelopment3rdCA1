package web;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class SpendCredits extends HttpServlet {

	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		String gamerTag = request.getParameter("gamerTag");
		String amountStr = request.getParameter("amount");

		response.setContentType("text/html");
		PrintWriter out = response.getWriter();

		if (gamerTag == null || amountStr == null || gamerTag.trim().isEmpty() || amountStr.trim().isEmpty()) {
			out.println("<p>All fields are required. <a href='index.html'>Go back</a></p>");
			return;
		}

		int amount;
		try {
			amount = Integer.parseInt(amountStr);
			if (amount < 1)
				throw new NumberFormatException();
		} catch (NumberFormatException e) {
			out.println("<p>Invalid amount. Must be a positive number. <a href='index.html'>Go back</a></p>");
			return;
		}

		Connection connection = null;
		PreparedStatement stmt = null;

		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/Web_Development?serverTimezone=UTC",
					"root", "root");

			// Check current credits
			stmt = connection.prepareStatement("SELECT credits FROM players WHERE gamer_tag = ?");
			stmt.setString(1, gamerTag);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				int currentCredits = rs.getInt("credits");
				if (amount > currentCredits) {
					out.println("<p>Cannot spend more credits than you have. Current balance: <strong>" + currentCredits
							+ "</strong> credits</p>");
					out.println("<p><a href='index.html'>Go back</a></p>");
				} else {
					rs.close();

					// Subtract credits
					stmt = connection.prepareStatement("UPDATE players SET credits = credits - ? WHERE gamer_tag = ?");
					stmt.setInt(1, amount);
					stmt.setString(2, gamerTag);
					stmt.executeUpdate();

					// Show new balance
					stmt = connection.prepareStatement("SELECT credits FROM players WHERE gamer_tag = ?");
					stmt.setString(1, gamerTag);
					rs = stmt.executeQuery();
					if (rs.next()) {
						int newBalance = rs.getInt("credits");
						out.println("<h3>Credits Spent!</h3>");
						out.println("<p>" + amount + " credits spent from " + gamerTag + "'s account.</p>");
						out.println("<p>New balance: <strong>" + newBalance + "</strong> credits</p>");
						out.println("<p><a href='index.html'>Logout</a></p>");
					}
					rs.close();
				}
			} else {
				out.println("<p>Error: Gamer tag not found. <a href='index.html'>Go back</a></p>");
			}

		} catch (SQLException | ClassNotFoundException e) {
			e.printStackTrace(out);
		} finally {
			try {
				if (stmt != null)
					stmt.close();
				if (connection != null)
					connection.close();
			} catch (SQLException e) {
				e.printStackTrace(out);
			}
		}
	}
}