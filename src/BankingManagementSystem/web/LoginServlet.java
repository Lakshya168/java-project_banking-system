package BankingManagementSystem.web;

import BankingManagementSystem.BankService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final BankService bankService = new BankService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {
            boolean authenticated = bankService.authenticateUser(email, password);
            if (authenticated) {
                request.getSession(true).setAttribute("userEmail", email.trim().toLowerCase());
                response.sendRedirect(request.getContextPath() + "/dashboard");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/index.jsp?error=Invalid+email+or+password");
        } catch (Exception ex) {
            throw new ServletException("Unable to login", ex);
        }
    }
}
