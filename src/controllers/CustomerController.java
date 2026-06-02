package controllers;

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
    private void initialize() {
        if (availableFlightsList != null) {
            // Show a friendly summary for each flight in the list.
            availableFlightsList.setCellFactory(listView -> new ListCell<Flight>() {
                @Override
                protected void updateItem(Flight item, boolean empty) {
                    super.updateItem(item, empty);

                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText("Flight " + item.getFlightNumber()
                                + " | " + item.getOriginLabel() + " -> " + item.getDestinationLabel()
                                + " | " + item.getScheduleLabel()
                                + " | Price: " + item.getPrice()
                                + " | Seats: " + item.getSeats());
                    }
                }
            });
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

        String pnr = bookingManager.bookFlight(passengerName, bookingSurname, selectedFlight.getId());

        if (pnr != null) {
            showInfo("Booking Successful", "Your flight has been booked.\nPNR: " + pnr);
            passengerNameField.clear();
            bookingSurnameField.clear();
            refreshFlightsTable();
        } else {
            showError("Booking Failed", "Could not book this flight. Check seats or database.");
        }
    }

    private void refreshFlightsTable() {
        List<Flight> flights = flightManager.getAvailableFlights();
        ObservableList<Flight> tableData = FXCollections.observableArrayList(flights);
        availableFlightsList.setItems(tableData);
    }

    private void loadCityLists() {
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
    }

    @FXML
    private void handleMyBookingSearch() {
        String pnr = pnrField.getText().trim();
        String surname = surnameField.getText().trim();

        if (pnr.isEmpty() || surname.isEmpty()) {
            showError("Missing Fields", "Please enter PNR number and surname.");
            return;
        }

        String summary = bookingManager.getBookingSummary(pnr, surname);

        if (summary == null) {
            showError("Booking Not Found", "No booking matched that PNR and surname.");
            return;
        }

        showInfo("My Booking", summary);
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
