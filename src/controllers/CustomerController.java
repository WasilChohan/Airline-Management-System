package controllers;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import database.BookingManager;
import database.FlightManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import models.Flight;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;

public class CustomerController {

    private final FlightManager flightManager = new FlightManager();
    private final BookingManager bookingManager = new BookingManager();

    @FXML
    private ComboBox<String> fromCityBox;

    @FXML
    private ComboBox<String> toCityBox;

    @FXML
    private TextField passengerNameField;

    @FXML
    private TextField bookingSurnameField;

    @FXML
    private ListView<Flight> availableFlightsList;

    @FXML
    private VBox flightSection;

    @FXML
    private VBox checkinSection;

    @FXML
    private VBox bookingSection;

    @FXML
    private VBox statusSection;

    @FXML
    private VBox schedulesSection;

    @FXML
    private TextField pnrField;

    @FXML
    private TextField surnameField;

    @FXML
    private TextField checkInPnrField;

    @FXML
    private TextField checkInSurnameField;

    @FXML
    private Label checkInResultLabel;

    @FXML
    private TextField statusFlightNumberField;

    @FXML
    private Label flightStatusResultLabel;

    @FXML
    private ListView<Flight> scheduleFlightsList;

    @FXML
    private void initialize() {
        if (availableFlightsList != null) {
            // Show a friendly summary for each flight in the list.
            availableFlightsList.setCellFactory(listView -> createFlightCell(true));
        }

        if (scheduleFlightsList != null) {
            scheduleFlightsList.setCellFactory(listView -> createFlightCell(false));
        }

        loadCityLists();
        showSection("flight");
    }

    @FXML
    private void handleShowFlight() {
        showSection("flight");
    }

    @FXML
    private void handleShowCheckin() {
        showSection("checkin");
    }

    @FXML
    private void handleShowBooking() {
        showSection("booking");
    }

    @FXML
    private void handleShowStatus() {
        showSection("status");
    }

    @FXML
    private void handleShowSchedules() {
        try {
            List<Flight> schedules = flightManager.getAvailableFlights();
            scheduleFlightsList.setItems(FXCollections.observableArrayList(schedules));
        } catch (SQLException e) {
            showError("Schedules Unavailable", "Could not load schedules: " + e.getMessage());
        }
        showSection("schedules");
    }

    @FXML
    private void handleSearchFlights() {
        String originText = fromCityBox.getValue();
        String destinationText = toCityBox.getValue();

        if (originText == null || destinationText == null) {
            showError("Missing Selection", "Please choose both From and To cities.");
            return;
        }

        try {
            List<Flight> allFlights = flightManager.getAvailableFlights();
            List<Flight> filtered = new ArrayList<>();

            for (Flight flight : allFlights) {
                boolean originMatch = flight.getOriginLabel().equalsIgnoreCase(originText);
                boolean destinationMatch = flight.getDestinationLabel().equalsIgnoreCase(destinationText);

                if (originMatch && destinationMatch) {
                    filtered.add(flight);
                }
            }

            ObservableList<Flight> tableData = FXCollections.observableArrayList(filtered);
            availableFlightsList.setItems(tableData);
        } catch (SQLException e) {
            showError("Search Failed", "Could not search flights: " + e.getMessage());
        }
    }

    @FXML
    private void handleBookFlight() {
        Flight selectedFlight = availableFlightsList.getSelectionModel().getSelectedItem();
        String passengerName = passengerNameField.getText().trim();
        String bookingSurname = bookingSurnameField.getText().trim();

        if (selectedFlight == null) {
            showError("Missing Selection", "Please select a flight from the table.");
            return;
        }

        if (passengerName.isEmpty()) {
            showError("Missing Fields", "Please enter passenger name.");
            return;
        }

        if (bookingSurname.isEmpty()) {
            showError("Missing Fields", "Please enter passenger surname.");
            return;
        }

        String pnr;
        try {
            pnr = bookingManager.bookFlight(passengerName, bookingSurname, selectedFlight.getId());
        } catch (SQLException e) {
            showError("Booking Failed", "Could not save the booking: " + e.getMessage());
            return;
        }

        if (pnr != null) {
            showInfo("Booking Successful", "Your flight has been booked.\nPNR: " + pnr);
            passengerNameField.clear();
            bookingSurnameField.clear();
            refreshFlightsTable();
        } else {
            showError("Booking Failed", "No seats are available, or this flight is no longer bookable.");
        }
    }

    private void refreshFlightsTable() {
        try {
            List<Flight> flights = flightManager.getAvailableFlights();
            ObservableList<Flight> tableData = FXCollections.observableArrayList(flights);
            availableFlightsList.setItems(tableData);
        } catch (SQLException e) {
            showError("Flights Unavailable", "Could not refresh flights: " + e.getMessage());
        }
    }

    private void loadCityLists() {
        try {
            List<Flight> flights = flightManager.getAvailableFlights();
            Set<String> origins = new HashSet<>();
            Set<String> destinations = new HashSet<>();

            for (Flight flight : flights) {
                if (flight.getOriginLabel() != null && !flight.getOriginLabel().isEmpty()) {
                    origins.add(flight.getOriginLabel());
                }
                if (flight.getDestinationLabel() != null && !flight.getDestinationLabel().isEmpty()) {
                    destinations.add(flight.getDestinationLabel());
                }
            }

            fromCityBox.setItems(FXCollections.observableArrayList(origins));
            toCityBox.setItems(FXCollections.observableArrayList(destinations));
        } catch (SQLException e) {
            showError("Flights Unavailable", "Could not load city choices: " + e.getMessage());
        }
    }

    @FXML
    private void handleMyBookingSearch() {
        String pnr = pnrField.getText().trim();
        String surname = surnameField.getText().trim();

        if (pnr.isEmpty() || surname.isEmpty()) {
            showError("Missing Fields", "Please enter PNR number and surname.");
            return;
        }

        String summary;
        try {
            summary = bookingManager.getBookingSummary(pnr, surname);
        } catch (SQLException e) {
            showError("Booking Search Failed", "Could not load booking: " + e.getMessage());
            return;
        }

        if (summary == null) {
            showError("Booking Not Found", "No booking matched that PNR and surname.");
            return;
        }

        showInfo("My Booking", summary);
    }

    @FXML
    private void handleCheckIn() {
        String pnr = checkInPnrField.getText().trim();
        String surname = checkInSurnameField.getText().trim();
        if (pnr.isEmpty() || surname.isEmpty()) {
            showError("Missing Fields", "Enter your PNR and surname to check in.");
            return;
        }

        try {
            BookingManager.CheckInResult result = bookingManager.checkIn(pnr, surname);
            switch (result) {
                case SUCCESS:
                    checkInResultLabel.setText("Check-in complete for PNR " + pnr + ".");
                    break;
                case ALREADY_CHECKED_IN:
                    showError("Already Checked In", "This booking has already been checked in.");
                    break;
                case FLIGHT_UNAVAILABLE:
                    showError("Flight Unavailable", "Check-in is unavailable for this flight.");
                    break;
                case NOT_FOUND:
                    showError("Booking Not Found", "No booking matched that PNR and surname.");
                    break;
                default:
                    throw new IllegalStateException("Unexpected check-in result: " + result);
            }
        } catch (SQLException e) {
            showError("Check-In Failed", "Could not check in: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearchFlightStatus() {
        String flightNumber = statusFlightNumberField.getText().trim();
        if (flightNumber.isEmpty()) {
            showError("Missing Flight Number", "Enter a flight number to check its status.");
            return;
        }

        try {
            Flight flight = flightManager.findFlightByNumber(flightNumber);
            if (flight == null) {
                showError("Flight Not Found", "No flight matched that flight number.");
                return;
            }

            flightStatusResultLabel.setText(
                    "Flight " + flight.getFlightNumber()
                            + " | " + flight.getOriginLabel() + " -> " + flight.getDestinationLabel()
                            + " | Status: " + flight.getStatus()
                            + " | Seats: " + flight.getSeats());
        } catch (SQLException e) {
            showError("Status Search Failed", "Could not load flight status: " + e.getMessage());
        }
    }

    private ListCell<Flight> createFlightCell(boolean includePrice) {
        return new ListCell<Flight>() {
            @Override
            protected void updateItem(Flight item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }

                String summary = "Flight " + item.getFlightNumber()
                        + " | " + item.getOriginLabel() + " -> " + item.getDestinationLabel()
                        + " | " + item.getScheduleLabel()
                        + " | Seats: " + item.getSeats();
                setText(includePrice ? summary + " | Price: " + item.getPrice() : summary);
            }
        };
    }

    private void showSection(String section) {
        setSectionVisible(flightSection, "flight".equals(section));
        setSectionVisible(checkinSection, "checkin".equals(section));
        setSectionVisible(bookingSection, "booking".equals(section));
        setSectionVisible(statusSection, "status".equals(section));
        setSectionVisible(schedulesSection, "schedules".equals(section));
    }

    private void setSectionVisible(VBox box, boolean visible) {
        if (box == null) {
            return;
        }

        box.setVisible(visible);
        box.setManaged(visible);
    }

    @FXML
    private void handleBackToLogin() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/views/LoginView.fxml"));
            Stage stage = (Stage) availableFlightsList.getScene().getWindow();
            Scene scene = new Scene(root, 520, 320);
            stage.setTitle("Airline Management System");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            showError("Navigation Error", "Failed to go back to login.");
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
