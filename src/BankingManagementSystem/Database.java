package BankingManagementSystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:h2:./data/banking_system;MODE=MySQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=TRUE";
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void initializeSchema(Connection connection) throws SQLException {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "full_name VARCHAR(100) NOT NULL," +
                "email VARCHAR(255) NOT NULL UNIQUE," +
                "password VARCHAR(255) NOT NULL" +
                ")";

        String createAccountsTable = "CREATE TABLE IF NOT EXISTS accounts (" +
                "account_number BIGINT PRIMARY KEY," +
                "full_name VARCHAR(100) NOT NULL," +
                "email VARCHAR(255) NOT NULL UNIQUE," +
                "balance DOUBLE NOT NULL," +
                "security_pin VARCHAR(10) NOT NULL," +
                "CONSTRAINT fk_accounts_users FOREIGN KEY (email) REFERENCES users(email)" +
                ")";

        try (Statement statement = connection.createStatement()) {
            statement.execute(createUsersTable);
            statement.execute(createAccountsTable);
        }
    }
}
