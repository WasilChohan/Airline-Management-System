package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Change these values to match your database setup.
    private static final String URL = "jdbc:mysql://localhost:3306/airline_db";
    private static final String USER = "root";
    private static final String PASSWORD = "12345";

    public Connection getConnection() {
        Connection connection = null;

        try {
            // This line helps ensure the driver is loaded (use the correct driver for your DB).
            Class.forName("com.mysql.cj.jdbc.Driver");

            // DriverManager connects using the URL, username, and password.
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            // If the driver class is missing, Java cannot connect to the database.
            System.out.println("Database driver not found.");
            System.out.println(e.getMessage());
        } catch (SQLException e) {
            // SQL errors happen if the URL/credentials are wrong or the DB is down.
            System.out.println("Database connection failed.");
            System.out.println(e.getMessage());
        }

        return connection;
    }

    public static void main(String[] args) {
        // Simple test to check if the connection works.
        DatabaseConnection db = new DatabaseConnection();
        Connection connection = db.getConnection();

        if (connection != null) {
            System.out.println("Database connection successful.");
        } else {
            System.out.println("Database connection failed.");
        }
    }
}
