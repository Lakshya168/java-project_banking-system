package BankingManagementSystem.web;

import BankingManagementSystem.BankService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final BankService bankService = new BankService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = (String) request.getSession(true).getAttribute("userEmail");
        if (email == null || email.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/index.jsp?error=Please+login+first");
            return;
        }

        try {
            BankService.AccountInfo account = bankService.getAccountByEmail(email);
            request.setAttribute("account", account);
            request.getRequestDispatcher("/WEB-INF/jsp/dashboard.jsp").forward(request, response);
        } catch (Exception ex) {
            throw new ServletException("Unable to load dashboard", ex);
        }
    }
}
