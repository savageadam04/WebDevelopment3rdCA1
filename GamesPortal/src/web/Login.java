package web;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Login extends HttpServlet {

    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        //  Get input from form
        String gamerTag = request.getParameter("gamerTag");
        String password = request.getParameter("password");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        //  Validate input
        if (gamerTag == null || password == null || gamerTag.trim().isEmpty() || password.trim().isEmpty()) {
            out.println("<p>All fields are required. <a href='index.html'>Go back</a></p>");
            return;
        }

        Connection connection = null;
        PreparedStatement stmt = null;

        try {
            //  Load JDBC driver and connect
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/Web_Development?serverTimezone=UTC",
                    "root", "root");

            //  Check credentials
            stmt = connection.prepareStatement(
                    "SELECT credits FROM players WHERE gamer_tag = ? AND password1 = ?");
            stmt.setString(1, gamerTag);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int credits = rs.getInt("credits");
                out.println("<h3>Login Successful!</h3>");
                out.println("<p>Welcome, " + gamerTag + "!</p>");
                out.println("<p>Your current credits: " + credits + "</p>");
                out.println("<p><a href='addCredits.html'>Add Credits</a> | <a href='spendCredits.html'>Spend Credits</a></p>");
            } else {
                out.println("<p>Invalid gamer tag or password. <a href='index.html'>Try again</a></p>");
            }

            rs.close();

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace(out);
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace(out);
            }
        }
    }
