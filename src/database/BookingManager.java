package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.SecureRandom;

public class BookingManager {
    public enum CheckInResult {
        SUCCESS,
        NOT_FOUND,
        ALREADY_CHECKED_IN,
        FLIGHT_UNAVAILABLE
    }

    private final DatabaseConnection dbConnection;
    private final SecureRandom random = new SecureRandom();
    private static final String PNR_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int PNR_LENGTH = 8;

    public BookingManager() {
        // Use the same connection helper class used in the project.
        this.dbConnection = new DatabaseConnection();
    }

    public String bookFlight(String passengerName, String surname, int flightId) throws SQLException {
        String updateSeatsSql = "UPDATE flights SET seats = seats - 1 "
                + "WHERE id = ? AND seats > 0 AND status = 'AVAILABLE'";
        String insertBookingSql = "INSERT INTO bookings (pnr, passenger_name, surname, flight_id) VALUES (?, ?, ?, ?)";

        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }

        try (connection) {
            try {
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
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    public CheckInResult checkIn(String pnr, String surname) throws SQLException {
        String updateSql = "UPDATE bookings b "
                + "JOIN flights f ON b.flight_id = f.id "
                + "SET b.checked_in = TRUE "
                + "WHERE b.pnr = ? AND LOWER(b.surname) = LOWER(?) "
                + "AND b.checked_in = FALSE AND f.status = 'AVAILABLE'";
        String lookupSql = "SELECT b.checked_in, f.status "
                + "FROM bookings b JOIN flights f ON b.flight_id = f.id "
                + "WHERE b.pnr = ? AND LOWER(b.surname) = LOWER(?)";

        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }

        try (connection;
             PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
            updateStatement.setString(1, pnr);
            updateStatement.setString(2, surname);
            if (updateStatement.executeUpdate() > 0) {
                return CheckInResult.SUCCESS;
            }

            try (PreparedStatement lookupStatement = connection.prepareStatement(lookupSql)) {
                lookupStatement.setString(1, pnr);
                lookupStatement.setString(2, surname);
                try (ResultSet resultSet = lookupStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        return CheckInResult.NOT_FOUND;
                    }
                    if (resultSet.getBoolean("checked_in")) {
                        return CheckInResult.ALREADY_CHECKED_IN;
                    }
                    return CheckInResult.FLIGHT_UNAVAILABLE;
                }
            }
        }
    }

    public String getBookingSummary(String pnr, String surname) throws SQLException {
        String sql = "SELECT b.pnr, b.passenger_name, b.surname, b.checked_in, f.flight_number, "
                + "f.origin_city, f.origin_country, f.destination_city, f.destination_country, "
                + "f.schedule_type, f.schedule_detail, f.status "
                + "FROM bookings b JOIN flights f ON b.flight_id = f.id "
                + "WHERE b.pnr = ? AND LOWER(b.surname) = LOWER(?)";

        Connection connection = dbConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }

        try (connection;
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pnr);
            statement.setString(2, surname);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    String passengerName = resultSet.getString("passenger_name");
                    boolean checkedIn = resultSet.getBoolean("checked_in");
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
                            + "\nStatus: " + status
                            + "\nCheck-in: " + (checkedIn ? "Complete" : "Not checked in");
                }
            }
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
