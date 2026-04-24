package BankingManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BankService {

    public static final class AccountInfo {
        private final long accountNumber;
        private final String fullName;
        private final String email;
        private final double balance;

        public AccountInfo(long accountNumber, String fullName, String email, double balance) {
            this.accountNumber = accountNumber;
            this.fullName = fullName;
            this.email = email;
            this.balance = balance;
        }

        public long getAccountNumber() {
            return accountNumber;
        }

        public String getFullName() {
            return fullName;
        }

        public String getEmail() {
            return email;
        }

        public double getBalance() {
            return balance;
        }
    }

    public BankService() {
    }

    public void initializeSchema() throws SQLException {
        try (Connection connection = Database.getConnection()) {
            Database.initializeSchema(connection);
        }
    }

    public boolean registerUser(String fullName, String email, String password) throws SQLException {
        if (isBlank(fullName) || isBlank(email) || isBlank(password)) {
            return false;
        }

        try (Connection connection = Database.getConnection()) {
            if (userExists(connection, email)) {
                return false;
            }

            String sql = "INSERT INTO users(full_name, email, password) VALUES (?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, fullName.trim());
                statement.setString(2, email.trim().toLowerCase());
                statement.setString(3, password);
                return statement.executeUpdate() > 0;
            }
        }
    }

    public boolean authenticateUser(String email, String password) throws SQLException {
        if (isBlank(email) || isBlank(password)) {
            return false;
        }

        String sql = "SELECT 1 FROM users WHERE email = ? AND password = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim().toLowerCase());
            statement.setString(2, password);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public AccountInfo getAccountByEmail(String email) throws SQLException {
        if (isBlank(email)) {
            return null;
        }

        String sql = "SELECT account_number, full_name, email, balance FROM accounts WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim().toLowerCase());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                return new AccountInfo(
                        resultSet.getLong("account_number"),
                        resultSet.getString("full_name"),
                        resultSet.getString("email"),
                        resultSet.getDouble("balance")
                );
            }
        }
    }

    public Long openAccount(String fullName, String email, double initialBalance, String securityPin) throws SQLException {
        if (isBlank(fullName) || isBlank(email) || isBlank(securityPin) || initialBalance < 0) {
            return null;
        }

        try (Connection connection = Database.getConnection()) {
            if (accountExists(connection, email)) {
                return null;
            }

            long accountNumber = nextAccountNumber(connection);
            String sql = "INSERT INTO accounts(account_number, full_name, email, balance, security_pin) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, accountNumber);
                statement.setString(2, fullName.trim());
                statement.setString(3, email.trim().toLowerCase());
                statement.setDouble(4, initialBalance);
                statement.setString(5, securityPin.trim());
                int rows = statement.executeUpdate();
                return rows > 0 ? accountNumber : null;
            }
        }
    }

    public boolean credit(long accountNumber, double amount, String securityPin) throws SQLException {
        if (accountNumber <= 0 || amount <= 0 || isBlank(securityPin)) {
            return false;
        }

        String verifySql = "SELECT 1 FROM accounts WHERE account_number = ? AND security_pin = ?";
        String creditSql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement verifyStatement = connection.prepareStatement(verifySql)) {
                verifyStatement.setLong(1, accountNumber);
                verifyStatement.setString(2, securityPin.trim());
                try (ResultSet resultSet = verifyStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        connection.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement creditStatement = connection.prepareStatement(creditSql)) {
                creditStatement.setDouble(1, amount);
                creditStatement.setLong(2, accountNumber);
                int rows = creditStatement.executeUpdate();
                if (rows > 0) {
                    connection.commit();
                    return true;
                }
            }

            connection.rollback();
            return false;
        }
    }

    public boolean debit(long accountNumber, double amount, String securityPin) throws SQLException {
        if (accountNumber <= 0 || amount <= 0 || isBlank(securityPin)) {
            return false;
        }

        String verifySql = "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?";
        String debitSql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            double currentBalance;

            try (PreparedStatement verifyStatement = connection.prepareStatement(verifySql)) {
                verifyStatement.setLong(1, accountNumber);
                verifyStatement.setString(2, securityPin.trim());
                try (ResultSet resultSet = verifyStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        connection.rollback();
                        return false;
                    }
                    currentBalance = resultSet.getDouble("balance");
                }
            }

            if (amount > currentBalance) {
                connection.rollback();
                return false;
            }

            try (PreparedStatement debitStatement = connection.prepareStatement(debitSql)) {
                debitStatement.setDouble(1, amount);
                debitStatement.setLong(2, accountNumber);
                int rows = debitStatement.executeUpdate();
                if (rows > 0) {
                    connection.commit();
                    return true;
                }
            }

            connection.rollback();
            return false;
        }
    }

    public boolean transfer(long senderAccountNumber, long receiverAccountNumber, double amount, String securityPin) throws SQLException {
        if (senderAccountNumber <= 0 || receiverAccountNumber <= 0 || senderAccountNumber == receiverAccountNumber || amount <= 0 || isBlank(securityPin)) {
            return false;
        }

        String senderSql = "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?";
        String receiverSql = "SELECT 1 FROM accounts WHERE account_number = ?";
        String debitSql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        String creditSql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            double senderBalance;

            try (PreparedStatement senderStatement = connection.prepareStatement(senderSql)) {
                senderStatement.setLong(1, senderAccountNumber);
                senderStatement.setString(2, securityPin.trim());
                try (ResultSet resultSet = senderStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        connection.rollback();
                        return false;
                    }
                    senderBalance = resultSet.getDouble("balance");
                }
            }

            if (senderBalance < amount) {
                connection.rollback();
                return false;
            }

            try (PreparedStatement receiverStatement = connection.prepareStatement(receiverSql)) {
                receiverStatement.setLong(1, receiverAccountNumber);
                try (ResultSet resultSet = receiverStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        connection.rollback();
                        return false;
                    }
                }
            }

            int debitRows;
            int creditRows;
            try (PreparedStatement debitStatement = connection.prepareStatement(debitSql);
                 PreparedStatement creditStatement = connection.prepareStatement(creditSql)) {
                debitStatement.setDouble(1, amount);
                debitStatement.setLong(2, senderAccountNumber);
                creditStatement.setDouble(1, amount);
                creditStatement.setLong(2, receiverAccountNumber);
                debitRows = debitStatement.executeUpdate();
                creditRows = creditStatement.executeUpdate();
            }

            if (debitRows > 0 && creditRows > 0) {
                connection.commit();
                return true;
            }

            connection.rollback();
            return false;
        }
    }

    public Double getBalance(long accountNumber, String securityPin) throws SQLException {
        if (accountNumber <= 0 || isBlank(securityPin)) {
            return null;
        }

        String sql = "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountNumber);
            statement.setString(2, securityPin.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return resultSet.getDouble("balance");
            }
        }
    }

    private boolean userExists(Connection connection, String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim().toLowerCase());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private boolean accountExists(Connection connection, String email) throws SQLException {
        String sql = "SELECT 1 FROM accounts WHERE email = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim().toLowerCase());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private long nextAccountNumber(Connection connection) throws SQLException {
        String sql = "SELECT MAX(account_number) AS last_number FROM accounts";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            long seed = 10000100L;
            if (resultSet.next()) {
                long lastNumber = resultSet.getLong("last_number");
                if (!resultSet.wasNull()) {
                    return lastNumber + 1;
                }
            }
            return seed;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
