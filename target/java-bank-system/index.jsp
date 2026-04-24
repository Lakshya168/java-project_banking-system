<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Banking System - Login</title>
    <style>
        body { font-family: Segoe UI, Tahoma, sans-serif; max-width: 900px; margin: 24px auto; padding: 0 12px; }
        .row { display: flex; gap: 24px; flex-wrap: wrap; }
        .card { border: 1px solid #ddd; border-radius: 8px; padding: 16px; flex: 1 1 360px; }
        label { display: block; margin-top: 8px; }
        input { width: 100%; padding: 8px; margin-top: 4px; box-sizing: border-box; }
        button { margin-top: 12px; padding: 10px 14px; }
        .message { padding: 10px; border-radius: 6px; margin-bottom: 12px; }
        .error { background: #fde8e8; color: #9b1c1c; }
        .success { background: #e8f6ec; color: #1e7d32; }
    </style>
</head>
<body>
<h1>Banking System</h1>

<%
    String error = request.getParameter("error");
    String success = request.getParameter("success");
    if (error != null) {
%>
<div class="message error"><%= error %></div>
<% }
   if (success != null) {
%>
<div class="message success"><%= success %></div>
<% } %>

<div class="row">
    <div class="card">
        <h2>Register</h2>
        <form method="post" action="register">
            <label for="r-name">Full Name</label>
            <input id="r-name" type="text" name="fullName" required>

            <label for="r-email">Email</label>
            <input id="r-email" type="email" name="email" required>

            <label for="r-password">Password</label>
            <input id="r-password" type="password" name="password" required>

            <button type="submit">Create User</button>
        </form>
    </div>

    <div class="card">
        <h2>Login</h2>
        <form method="post" action="login">
            <label for="l-email">Email</label>
            <input id="l-email" type="email" name="email" required>

            <label for="l-password">Password</label>
            <input id="l-password" type="password" name="password" required>

            <button type="submit">Sign In</button>
        </form>
    </div>
</div>
</body>
</html>
