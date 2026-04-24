package BankingManagementSystem.web;

import BankingManagementSystem.BankService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/credit")
public class CreditServlet extends HttpServlet {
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

            double amount = Double.parseDouble(request.getParameter("amount"));
            String pin = request.getParameter("securityPin");
            boolean ok = bankService.credit(account.getAccountNumber(), amount, pin);
            if (ok) {
                response.sendRedirect(request.getContextPath() + "/dashboard?success=Amount+credited+successfully");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/dashboard?error=Credit+failed.+Check+amount+or+PIN");
        } catch (NumberFormatException ex) {
            response.sendRedirect(request.getContextPath() + "/dashboard?error=Amount+must+be+a+valid+number");
        } catch (Exception ex) {
            throw new ServletException("Unable to credit amount", ex);
        }
    }
}
