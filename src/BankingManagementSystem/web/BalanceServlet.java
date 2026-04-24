package BankingManagementSystem.web;

import BankingManagementSystem.BankService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/balance")
public class BalanceServlet extends HttpServlet {
    private final BankService bankService = new BankService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = (String) request.getSession(true).getAttribute("userEmail");
        if (email == null || email.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/index.jsp?error=Please+login+first");
            return;
        }

        try {
            BankService.AccountInfo account = bankService.getAccountByEmail(email);
            if (account == null) {
                response.sendRedirect(request.getContextPath() + "/dashboard?error=Open+an+account+first");
                return;
            }

            String pin = request.getParameter("securityPin");
            Double balance = bankService.getBalance(account.getAccountNumber(), pin);
            if (balance != null) {
                response.sendRedirect(request.getContextPath() + "/dashboard?success=Current+balance+is+" + balance);
                return;
            }
            response.sendRedirect(request.getContextPath() + "/dashboard?error=Invalid+PIN");
        } catch (Exception ex) {
            throw new ServletException("Unable to fetch balance", ex);
        }
    }
}
