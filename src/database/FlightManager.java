package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.Flight;

public class FlightManager {
    private final DatabaseConnection dbConnection;

    public FlightManager() {
        // Use the same connection helper class used in the project.
        this.dbConnection = new DatabaseConnection();
    }

    // CREATE
    public boolean addFlight(String flightNumber, String originCity, String originCountry,
                             String destinationCity, String destinationCountry, double price,
                             int seats, String status, String scheduleType, String scheduleDetail) {
        String sql = "INSERT INTO flights (flight_number, origin_city, origin_country, destination_city, destination_country, price, seats, status, schedule_type, schedule_detail) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            System.out.println("Failed to add flight: database is unavailable.");
            return false;
        }

        try (connection;
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Fill the placeholders in the SQL query from left to right.
            statement.setString(1, flightNumber);
            statement.setString(2, originCity);
            statement.setString(3, originCountry);
            statement.setString(4, destinationCity);
            statement.setString(5, destinationCountry);
            statement.setDouble(6, price);
            statement.setInt(7, seats);
            statement.setString(8, status);
            statement.setString(9, scheduleType);
            statement.setString(10, scheduleDetail);

            int rowsInserted = statement.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            // If something goes wrong (bad SQL or DB error), show a simple message.
            System.out.println("Failed to add flight.");
            System.out.println(e.getMessage());
            return false;
        }
    }

    // READ
    public List<Flight> getAvailableFlights() throws SQLException {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT id, flight_number, origin_city, origin_country, destination_city, destination_country, "
               + "price, seats, status, schedule_type, schedule_detail "
                   + "FROM flights WHERE status = 'AVAILABLE' AND seats > 0";

        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }

        try (connection;
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            // Read each row and build a simple string summary.
            while (resultSet.next()) {
                flights.add(readFlight(resultSet));
            }
        }

        return flights;
    }

    public Flight findFlightByNumber(String flightNumber) throws SQLException {
        String sql = "SELECT id, flight_number, origin_city, origin_country, destination_city, destination_country, "
                + "price, seats, status, schedule_type, schedule_detail "
                + "FROM flights WHERE UPPER(flight_number) = UPPER(?)";

        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }

        try (connection;
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, flightNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? readFlight(resultSet) : null;
            }
        }
    }

    private Flight readFlight(ResultSet resultSet) throws SQLException {
        return new Flight(
                resultSet.getInt("id"),
                resultSet.getString("flight_number"),
                resultSet.getString("origin_city"),
                resultSet.getString("origin_country"),
                resultSet.getString("destination_city"),
                resultSet.getString("destination_country"),
                resultSet.getDouble("price"),
                resultSet.getInt("seats"),
                resultSet.getString("status"),
                resultSet.getString("schedule_type"),
                resultSet.getString("schedule_detail"));
    }

    // UPDATE
    public boolean updateFlightPrice(int flightId, double newPrice) {
        String sql = "UPDATE flights SET price = ? WHERE id = ?";

        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            System.out.println("Failed to update flight price: database is unavailable.");
            return false;
        }

        try (connection;
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, newPrice);
            statement.setInt(2, flightId);

            int rowsUpdated = statement.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Failed to update flight price.");
            System.out.println(e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean cancelFlight(int flightId) {
        // Instead of deleting the row, we mark it as cancelled.
        String sql = "UPDATE flights SET status = 'CANCELLED' WHERE id = ?";

        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            System.out.println("Failed to cancel flight: database is unavailable.");
            return false;
        }

        try (connection;
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, flightId);

            int rowsUpdated = statement.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Failed to cancel flight.");
            System.out.println(e.getMessage());
            return false;
        }
    }
}
