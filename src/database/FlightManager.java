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

        try (Connection connection = dbConnection.getConnection();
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
    public List<Flight> getAvailableFlights() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT id, flight_number, origin_city, origin_country, destination_city, destination_country, "
               + "price, seats, status, schedule_type, schedule_detail "
                   + "FROM flights WHERE status = 'AVAILABLE' AND seats > 0";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            // Read each row and build a simple string summary.
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String flightNumber = resultSet.getString("flight_number");
                String originCity = resultSet.getString("origin_city");
                String originCountry = resultSet.getString("origin_country");
                String destinationCity = resultSet.getString("destination_city");
                String destinationCountry = resultSet.getString("destination_country");
                double price = resultSet.getDouble("price");
                int seats = resultSet.getInt("seats");
                String status = resultSet.getString("status");
                String scheduleType = resultSet.getString("schedule_type");
                String scheduleDetail = resultSet.getString("schedule_detail");

                Flight flight = new Flight(id, flightNumber, originCity, originCountry,
                    destinationCity, destinationCountry, price, seats, status, scheduleType, scheduleDetail);
                flights.add(flight);
            }
        } catch (SQLException e) {
            System.out.println("Failed to read available flights.");
            System.out.println(e.getMessage());
        }

        return flights;
    }

    // UPDATE
    public boolean updateFlightPrice(int flightId, double newPrice) {
        String sql = "UPDATE flights SET price = ? WHERE id = ?";

        try (Connection connection = dbConnection.getConnection();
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

        try (Connection connection = dbConnection.getConnection();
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
