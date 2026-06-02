package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.SecureRandom;

public class BookingManager {
    private final DatabaseConnection dbConnection;
    private final SecureRandom random = new SecureRandom();
    private static final String PNR_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int PNR_LENGTH = 8;

    public BookingManager() {
        // Use the same connection helper class used in the project.
        this.dbConnection = new DatabaseConnection();
    }

    public String bookFlight(String passengerName, String surname, int flightId) {
        String updateSeatsSql = "UPDATE flights SET seats = seats - 1 "
                + "WHERE id = ? AND seats > 0 AND status = 'AVAILABLE'";
        String insertBookingSql = "INSERT INTO bookings (pnr, passenger_name, surname, flight_id) VALUES (?, ?, ?, ?)";

        try (Connection connection = dbConnection.getConnection()) {
            if (connection == null) {
                System.out.println("Database connection is not available.");
                return null;
            }

            // Use a simple transaction so seat update and booking insert stay together.
            connection.setAutoCommit(false);

            try (PreparedStatement updateStatement = connection.prepareStatement(updateSeatsSql)) {
                updateStatement.setInt(1, flightId);
                int rowsUpdated = updateStatement.executeUpdate();

                if (rowsUpdated == 0) {
                    connection.rollback();
                    System.out.println("No seats available for this flight.");
                    return null;
                }
            }

            String pnr = generateUniquePnr(connection);
            if (pnr == null) {
                connection.rollback();
                System.out.println("Failed to generate a unique PNR.");
                return null;
            }

            try (PreparedStatement insertStatement = connection.prepareStatement(insertBookingSql)) {
                insertStatement.setString(1, pnr);
                insertStatement.setString(2, passengerName);
                insertStatement.setString(3, surname);
                insertStatement.setInt(4, flightId);
                insertStatement.executeUpdate();
            }

            connection.commit();
            return pnr;
        } catch (SQLException e) {
            System.out.println("Failed to book flight.");
            System.out.println(e.getMessage());
            return null;
        }
    }

    public String getBookingSummary(String pnr, String surname) {
        String sql = "SELECT b.pnr, b.passenger_name, b.surname, f.flight_number, "
                + "f.origin_city, f.origin_country, f.destination_city, f.destination_country, "
                + "f.schedule_type, f.schedule_detail, f.status "
                + "FROM bookings b JOIN flights f ON b.flight_id = f.id "
                + "WHERE b.pnr = ? AND LOWER(b.surname) = LOWER(?)";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (connection == null) {
                System.out.println("Database connection is not available.");
                return null;
            }

            statement.setString(1, pnr);
            statement.setString(2, surname);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    String passengerName = resultSet.getString("passenger_name");
                    String flightNumber = resultSet.getString("flight_number");
                    String originCity = resultSet.getString("origin_city");
                    String originCountry = resultSet.getString("origin_country");
                    String destinationCity = resultSet.getString("destination_city");
                    String destinationCountry = resultSet.getString("destination_country");
                    String scheduleType = resultSet.getString("schedule_type");
                    String scheduleDetail = resultSet.getString("schedule_detail");
                    String status = resultSet.getString("status");

                    String originLabel = formatLocation(originCity, originCountry);
                    String destinationLabel = formatLocation(destinationCity, destinationCountry);
                    String scheduleLabel = formatSchedule(scheduleType, scheduleDetail);

                    return "PNR: " + pnr
                            + "\nPassenger: " + passengerName
                            + "\nFlight: " + flightNumber
                            + "\nRoute: " + originLabel + " -> " + destinationLabel
                            + "\nSchedule: " + scheduleLabel
                            + "\nStatus: " + status;
                }
            }
        } catch (SQLException e) {
            System.out.println("Failed to load booking.");
            System.out.println(e.getMessage());
        }

        return null;
    }

    private String generateUniquePnr(Connection connection) throws SQLException {
        for (int attempt = 0; attempt < 10; attempt++) {
            String candidate = generatePnr();
            if (!pnrExists(connection, candidate)) {
                return candidate;
            }
        }

        return null;
    }

    private boolean pnrExists(Connection connection, String pnr) throws SQLException {
        String sql = "SELECT 1 FROM bookings WHERE pnr = ? LIMIT 1";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pnr);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private String generatePnr() {
        StringBuilder builder = new StringBuilder(PNR_LENGTH);
        for (int i = 0; i < PNR_LENGTH; i++) {
            int index = random.nextInt(PNR_CHARS.length());
            builder.append(PNR_CHARS.charAt(index));
        }
        return builder.toString();
    }

    private String formatLocation(String city, String country) {
        String safeCity = city == null ? "" : city.trim();
        String safeCountry = country == null ? "" : country.trim();

        if (safeCity.isEmpty()) {
            return safeCountry;
        }

        if (safeCountry.isEmpty()) {
            return safeCity;
        }

        return safeCity + ", " + safeCountry;
    }

    private String formatSchedule(String scheduleType, String scheduleDetail) {
        if (scheduleType == null || scheduleType.isEmpty()) {
            return scheduleDetail == null ? "" : scheduleDetail;
        }

        if (scheduleDetail == null || scheduleDetail.isEmpty()) {
            return scheduleType;
        }

        return scheduleType + " - " + scheduleDetail;
    }
}
