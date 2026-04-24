package BankingManagementSystem.web;

import BankingManagementSystem.BankService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/open-account")
public class OpenAccountServlet extends HttpServlet {
    private final BankService bankService = new BankService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = (String) request.getSession(true).getAttribute("userEmail");
        if (email == null || email.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/index.jsp?error=Please+login+first");
            return;
        }

        String fullName = request.getParameter("fullName");
        String initialBalanceValue = request.getParameter("initialBalance");
        String securityPin = request.getParameter("securityPin");

        try {
            double initialBalance = Double.parseDouble(initialBalanceValue);
            Long accountNumber = bankService.openAccount(fullName, email, initialBalance, securityPin);
            if (accountNumber != null) {
                response.sendRedirect(request.getContextPath() + "/dashboard?success=Account+opened+with+number+" + accountNumber);
                return;
            }
            response.sendRedirect(request.getContextPath() + "/dashboard?error=Unable+to+open+account");
        } catch (NumberFormatException ex) {
            response.sendRedirect(request.getContextPath() + "/dashboard?error=Initial+balance+must+be+a+number");
        } catch (Exception ex) {
            throw new ServletException("Unable to open account", ex);
        }
    }
}
