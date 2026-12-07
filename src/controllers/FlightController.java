package controllers;

import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import database.FlightManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Flight;

public class FlightController {

	private final FlightManager flightManager = new FlightManager();

	@FXML
	private TextField flightNumberField;

	@FXML
	private TextField originCityField;

	@FXML
	private TextField originCountryField;

	@FXML
	private TextField destinationCityField;

	@FXML
	private TextField destinationCountryField;

	@FXML
	private TextField priceField;

	@FXML
	private TextField seatsField;

	@FXML
	private ComboBox<String> scheduleTypeBox;

	@FXML
	private TextField scheduleDetailField;

	@FXML
	private TableView<Flight> flightsTable;

	@FXML
	private TableColumn<Flight, Integer> idColumn;

	@FXML
	private TableColumn<Flight, String> flightNumberColumn;

	@FXML
	private TableColumn<Flight, String> originColumn;

	@FXML
	private TableColumn<Flight, String> destinationColumn;

	@FXML
	private TableColumn<Flight, String> scheduleColumn;

	@FXML
	private TableColumn<Flight, Double> priceColumn;

	@FXML
	private TableColumn<Flight, Integer> seatsColumn;

	@FXML
	private TableColumn<Flight, String> statusColumn;

	@FXML
	private void initialize() {
		if (scheduleTypeBox != null) {
			scheduleTypeBox.getItems().setAll("WEEKLY", "MONTHLY");
			if (scheduleTypeBox.getSelectionModel().isEmpty()) {
				scheduleTypeBox.getSelectionModel().selectFirst();
			}
		}

		// Link each table column to a getter in the Flight class.
		if (idColumn != null) {
			idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
		}
		if (flightNumberColumn != null) {
			flightNumberColumn.setCellValueFactory(new PropertyValueFactory<>("flightNumber"));
		}
		if (originColumn != null) {
			originColumn.setCellValueFactory(new PropertyValueFactory<>("originLabel"));
		}
		if (destinationColumn != null) {
			destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destinationLabel"));
		}
		if (priceColumn != null) {
			priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
		}
		if (seatsColumn != null) {
			seatsColumn.setCellValueFactory(new PropertyValueFactory<>("seats"));
		}
		if (statusColumn != null) {
			statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
		}
		if (scheduleColumn != null) {
			scheduleColumn.setCellValueFactory(new PropertyValueFactory<>("scheduleLabel"));
		}

		refreshFlightsTable();
	}

	@FXML
	private void handleAddFlight() {
		// Read user input from the text fields.
		String flightNumber = flightNumberField.getText().trim();
		String originCity = originCityField.getText().trim();
		String originCountry = originCountryField.getText().trim();
		String destinationCity = destinationCityField.getText().trim();
		String destinationCountry = destinationCountryField.getText().trim();
		String priceText = priceField.getText().trim();
		String seatsText = seatsField.getText().trim();
		String scheduleType = scheduleTypeBox == null ? null : scheduleTypeBox.getValue();
		String scheduleDetail = scheduleDetailField.getText().trim();

		// Simple validation so empty values are not saved.
		if (flightNumber.isEmpty() || originCity.isEmpty() || originCountry.isEmpty()
				|| destinationCity.isEmpty() || destinationCountry.isEmpty()
				|| priceText.isEmpty() || seatsText.isEmpty()
				|| scheduleType == null || scheduleType.isEmpty() || scheduleDetail.isEmpty()) {
			showError("Missing Fields", "Please fill in all fields before adding a flight.");
			return;
		}

		if (originCity.equalsIgnoreCase(destinationCity)
				&& originCountry.equalsIgnoreCase(destinationCountry)) {
			showError("Invalid Route", "Origin and destination must be different locations.");
			return;
		}

		String validatedSchedule = validateSchedule(scheduleType, scheduleDetail);
		if (validatedSchedule == null) {
			return;
		}

		double price;
		int seats;

		try {
			price = Double.parseDouble(priceText);
			seats = Integer.parseInt(seatsText);
		} catch (NumberFormatException e) {
			showError("Invalid Input", "Price must be a number and seats must be a whole number.");
			return;
		}

		if (!Double.isFinite(price) || price <= 0) {
			showError("Invalid Input", "Price must be a positive, finite number.");
			return;
		}

		if (seats <= 0) {
			showError("Invalid Input", "Seats must be a positive whole number.");
			return;
		}

		String status = "AVAILABLE";

		boolean saved = flightManager.addFlight(flightNumber, originCity, originCountry,
				destinationCity, destinationCountry, price, seats, status, scheduleType, validatedSchedule);

		if (saved) {
			showInfo("Saved", "Flight saved successfully.");
			clearInputs();
			refreshFlightsTable();
		} else {
			showError("Save Failed", "Failed to save flight.");
		}
	}

	@FXML
	private void handleUpdatePrice() {
		Flight selectedFlight = flightsTable.getSelectionModel().getSelectedItem();

		if (selectedFlight == null) {
			showError("Missing Selection", "Please select a flight from the table first.");
			return;
		}

		String priceText = priceField.getText().trim();

		if (priceText.isEmpty()) {
			showError("Missing Fields", "Please enter a new price.");
			return;
		}

		double newPrice;

		try {
			newPrice = Double.parseDouble(priceText);
		} catch (NumberFormatException e) {
			showError("Invalid Input", "Price must be a number.");
			return;
		}

		if (!Double.isFinite(newPrice) || newPrice <= 0) {
			showError("Invalid Input", "Price must be a positive, finite number.");
			return;
		}

		boolean updated = flightManager.updateFlightPrice(selectedFlight.getId(), newPrice);

		if (updated) {
			showInfo("Updated", "Price updated successfully.");
			refreshFlightsTable();
		} else {
			showError("Update Failed", "Failed to update price.");
		}
	}

	@FXML
	private void handleCancelFlight() {
		Flight selectedFlight = flightsTable.getSelectionModel().getSelectedItem();

		if (selectedFlight == null) {
			showError("Missing Selection", "Please select a flight from the table first.");
			return;
		}

		boolean cancelled = flightManager.cancelFlight(selectedFlight.getId());

		if (cancelled) {
			showInfo("Cancelled", "Flight cancelled successfully.");
			refreshFlightsTable();
		} else {
			showError("Cancel Failed", "Failed to cancel flight.");
		}
	}

	private void refreshFlightsTable() {
		if (flightsTable == null) {
			// If the TableView is not connected in FXML, skip refresh.
			showError("Table Error", "TableView is not linked in FXML.");
			return;
		}

		try {
			List<Flight> flights = flightManager.getAvailableFlights();
			ObservableList<Flight> tableData = FXCollections.observableArrayList(flights);
			flightsTable.setItems(tableData);
		} catch (SQLException e) {
			showError("Flights Unavailable", "Could not load flights: " + e.getMessage());
		}
	}

	private void clearInputs() {
		flightNumberField.clear();
		originCityField.clear();
		originCountryField.clear();
		destinationCityField.clear();
		destinationCountryField.clear();
		priceField.clear();
		seatsField.clear();
		scheduleDetailField.clear();
	}

	@FXML
	private void handleBackToLogin() {
		try {
			Parent root = FXMLLoader.load(getClass().getResource("/views/LoginView.fxml"));
			Stage stage = (Stage) flightsTable.getScene().getWindow();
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

	private String validateSchedule(String scheduleType, String scheduleDetail) {
		String normalizedDetail = scheduleDetail.trim();

		if ("MONTHLY".equalsIgnoreCase(scheduleType)) {
			try {
				int dayOfMonth = Integer.parseInt(normalizedDetail);
				if (dayOfMonth < 1 || dayOfMonth > 31) {
					showError("Invalid Schedule", "Monthly schedule must be a day of month between 1 and 31.");
					return null;
				}
				return String.valueOf(dayOfMonth);
			} catch (NumberFormatException e) {
				showError("Invalid Schedule", "Monthly schedule must be a number like 5 or 15.");
				return null;
			}
		}

		if ("WEEKLY".equalsIgnoreCase(scheduleType)) {
			String[] parts = normalizedDetail.split(",", -1);
			Set<String> normalizedDays = new LinkedHashSet<>();
			for (String part : parts) {
				String day = normalizeWeekday(part);
				if (day == null) {
					showError("Invalid Schedule", "Use valid weekdays, for example Mon,Wed.");
					return null;
				}
				normalizedDays.add(day);
			}

			if (normalizedDays.isEmpty()) {
				showError("Invalid Schedule", "Weekly schedule must include days like Mon,Wed.");
				return null;
			}

			return String.join(", ", normalizedDays);
		}

		showError("Invalid Schedule", "Schedule type must be WEEKLY or MONTHLY.");
		return null;
	}

	private String normalizeWeekday(String value) {
		switch (value.trim().toLowerCase(Locale.ROOT)) {
			case "mon":
			case "monday":
				return "Mon";
			case "tue":
			case "tues":
			case "tuesday":
				return "Tue";
			case "wed":
			case "wednesday":
				return "Wed";
			case "thu":
			case "thur":
			case "thurs":
			case "thursday":
				return "Thu";
			case "fri":
			case "friday":
				return "Fri";
			case "sat":
			case "saturday":
				return "Sat";
			case "sun":
			case "sunday":
				return "Sun";
			default:
				return null;
		}
	}
}
