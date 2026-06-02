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

    public boolean registerCustomer(String name, String email, String password) {
        String sql = "INSERT INTO customers (name, email, password) VALUES (?, ?, ?)";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, password);

            int rowsInserted = statement.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            System.out.println("Failed to register customer.");
            System.out.println(e.getMessage());
            return false;
        }
    }

    public boolean validateCustomer(String email, String password) {
        String sql = "SELECT id FROM customers WHERE email = ? AND password = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            System.out.println("Failed to validate customer.");
            System.out.println(e.getMessage());
            return false;
        }
    }
}
