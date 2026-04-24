<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="BankingManagementSystem.BankService" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Banking Dashboard</title>
<style>
        body { font-family: Segoe UI, Tahoma, sans-serif; max-width: 900px; margin: 24px auto; padding: 0 12px; }
        .card { border: 1px solid #ddd; border-radius: 8px; padding: 16px; margin-bottom: 16px; }
        .message { padding: 10px; border-radius: 6px; margin-bottom: 12px; }
        .error { background: #fde8e8; color: #9b1c1c; }
        .success { background: #e8f6ec; color: #1e7d32; }
        .ops { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
        label { display: block; margin-top: 8px; }
        input { width: 100%; padding: 8px; margin-top: 4px; box-sizing: border-box; }
        button { margin-top: 12px; padding: 10px 14px; }
    </style>
</head>
<body>
<h1>Dashboard</h1>

<%
    String success = request.getParameter("success");
    String error = request.getParameter("error");
    if (success != null) {
%>
<div class="message success"><%= success %></div>
<% }
   if (error != null) {
%>
<div class="message error"><%= error %></div>
<% }

    BankService.AccountInfo account = (BankService.AccountInfo) request.getAttribute("account");
%>

<div class="card">
    <h2>User</h2>
    <p><strong>Email:</strong> <%= session.getAttribute("userEmail") %></p>
</div>

<% if (account == null) { %>
<div class="card">
    <h2>Open Account</h2>
    <form method="post" action="open-account">
        <label for="fullName">Full Name</label>
        <input id="fullName" type="text" name="fullName" required>

        <label for="initialBalance">Initial Balance</label>
        <input id="initialBalance" type="number" min="0" step="0.01" name="initialBalance" required>

        <label for="securityPin">Security Pin</label>
        <input id="securityPin" type="password" name="securityPin" required>

        <button type="submit">Open Account</button>
    </form>
</div>
<% } else { %>
<div class="card">
    <h2>Account Details</h2>
    <p><strong>Account Number:</strong> <%= account.getAccountNumber() %></p>
    <p><strong>Full Name:</strong> <%= account.getFullName() %></p>
    <p><strong>Balance:</strong> <%= account.getBalance() %></p>
</div>

<div class="ops">
    <div class="card">
        <h2>Credit Money</h2>
        <form method="post" action="credit">
            <label for="creditAmount">Amount</label>
            <input id="creditAmount" type="number" min="0.01" step="0.01" name="amount" required>

            <label for="creditPin">Security Pin</label>
            <input id="creditPin" type="password" name="securityPin" required>

            <button type="submit">Credit</button>
        </form>
    </div>

    <div class="card">
        <h2>Debit Money</h2>
        <form method="post" action="debit">
            <label for="debitAmount">Amount</label>
            <input id="debitAmount" type="number" min="0.01" step="0.01" name="amount" required>

            <label for="debitPin">Security Pin</label>
            <input id="debitPin" type="password" name="securityPin" required>

            <button type="submit">Debit</button>
        </form>
    </div>

    <div class="card">
        <h2>Transfer Money</h2>
        <form method="post" action="transfer">
            <label for="receiverAccount">Receiver Account Number</label>
            <input id="receiverAccount" type="number" min="1" step="1" name="receiverAccount" required>

            <label for="transferAmount">Amount</label>
            <input id="transferAmount" type="number" min="0.01" step="0.01" name="amount" required>

            <label for="transferPin">Security Pin</label>
            <input id="transferPin" type="password" name="securityPin" required>

            <button type="submit">Transfer</button>
        </form>
    </div>

    <div class="card">
        <h2>Check Balance</h2>
        <form method="post" action="balance">
            <label for="balancePin">Security Pin</label>
            <input id="balancePin" type="password" name="securityPin" required>

            <button type="submit">Check Balance</button>
        </form>
    </div>
</div>
<% } %>

<form method="post" action="logout">
    <button type="submit">Logout</button>
</form>
</body>
</html>
