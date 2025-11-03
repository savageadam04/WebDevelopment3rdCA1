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
        String password1 = request.getParameter("password1");

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        /**
        //  Validate input
        if (gamerTag == null || password == null || gamerTag.trim().isEmpty() || password.trim().isEmpty()) {
            out.println("<p>All fields are required. <a href='index.html'>Go back</a></p>");
            return;
        }
*/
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
            stmt.setString(2, password1);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int credits = rs.getInt("credits");
                
                out.println("<html><head><title>Manage Credits</title></head><body>");
                out.println("<h2>Welcome, " + gamerTag + "!</h2>");
                out.println("<p>Your current balance: <strong>" + credits + "</strong> credits</p>");
                out.println("<hr/>");

                // ADD CREDITS FORM
                out.println("<h3>Add Credits</h3>");
                out.println("<form method='get' action='addCredits'>");
                out.println("<input type='hidden' name='gamerTag' value='" + gamerTag + "'/>");
                out.println("<label>Amount to Add: <input type='number' name='amount' min='1' required/></label>");
                out.println("<button type='submit'>Add</button>");
                out.println("</form>");

                // SPEND CREDITS FORM
                out.println("<h3>Spend Credits</h3>");
                out.println("<form method='get' action='spendCredits'>");
                out.println("<input type='hidden' name='gamerTag' value='" + gamerTag + "'/>");
                out.println("<label>Amount to Spend: <input type='number' name='amount' min='1' required/></label>");
                out.println("<button type='submit'>Spend</button>");
                out.println("</form>");

                out.println("<hr/>");
                out.println("<p><a href='index.html'>Logout</a></p>");
                out.println("</body></html>");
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
}
