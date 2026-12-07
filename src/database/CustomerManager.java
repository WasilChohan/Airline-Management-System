package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerManager {
    private final DatabaseConnection dbConnection;

    public CustomerManager() {
        // Use the same connection helper class used in the project.
        this.dbConnection = new DatabaseConnection();
    }

    public boolean registerCustomer(String name, String email, String password) throws SQLException {
        String sql = "INSERT INTO customers (name, email, password) VALUES (?, ?, ?)";
        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }

        try (connection;
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, password);

            int rowsInserted = statement.executeUpdate();
            return rowsInserted > 0;
        }
    }

    public boolean validateCustomer(String email, String password) throws SQLException {
        String sql = "SELECT id FROM customers WHERE email = ? AND password = ?";
        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }

        try (connection;
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
}
