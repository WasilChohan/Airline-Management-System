package controllers;

import java.sql.SQLException;

import javafx.fxml.FXML;
import database.CustomerManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;

public class LoginController {

    private final CustomerManager customerManager = new CustomerManager();

    @FXML
    private TextField adminUsernameField;

    @FXML
    private PasswordField adminPasswordField;

    @FXML
    private TextField customerLoginEmailField;

    @FXML
    private PasswordField customerLoginPasswordField;

    @FXML
    private TextField customerNameField;

    @FXML
    private TextField customerEmailField;

    @FXML
    private PasswordField customerPasswordField;

    @FXML
    private VBox adminBox;

    @FXML
    private VBox customerBox;

    @FXML
    private void handleShowAdmin() {
        setBoxVisible(adminBox, true);
        setBoxVisible(customerBox, false);
    }

    @FXML
    private void handleShowCustomer() {
        setBoxVisible(customerBox, true);
        setBoxVisible(adminBox, false);
    }

    @FXML
    private void handleAdminLogin() {
        String username = adminUsernameField.getText().trim();
        String password = adminPasswordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Missing Fields", "Please enter admin username and password.");
            return;
        }

        if (!username.equals("admin") || !password.equals("123")) {
            showError("Invalid Login", "Invalid admin username or password.");
            return;
        }

        openScreen("/views/FlightView.fxml", "Admin Portal");
    }

    @FXML
    private void handleCustomerLogin() {
        String email = customerLoginEmailField.getText().trim();
        String password = customerLoginPasswordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Missing Fields", "Please enter email and password.");
            return;
        }

        boolean valid;
        try {
            valid = customerManager.validateCustomer(email, password);
        } catch (SQLException e) {
            showError("Database Error", "Could not validate customer login: " + e.getMessage());
            return;
        }

        if (!valid) {
            showError("Invalid Login", "Invalid customer login.");
            return;
        }

        openScreen("/views/CustomerView.fxml", "Customer Portal");
    }

    @FXML
    private void handleCustomerSignup() {
        String name = customerNameField.getText().trim();
        String email = customerEmailField.getText().trim();
        String password = customerPasswordField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("Missing Fields", "Please fill in all sign up fields.");
            return;
        }

        boolean created;
        try {
            created = customerManager.registerCustomer(name, email, password);
        } catch (SQLException e) {
            showError("Sign Up Failed", "Could not create account: " + e.getMessage());
            return;
        }

        if (created) {
            showInfo("Sign Up Successful", "Your account was created. Logging in now.");
            openScreen("/views/CustomerView.fxml", "Customer Portal");
        } else {
            showError("Sign Up Failed", "Could not create account. Try a different email.");
        }
    }

    private void openScreen(String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) adminUsernameField.getScene().getWindow();
            Scene scene = new Scene(root, 800, 520);
            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            String details = buildErrorDetails(e);
            showError("Screen Load Error", "Failed to load screen: " + fxmlPath + "\n" + details);
            e.printStackTrace();
        }
    }

    private void setBoxVisible(VBox box, boolean visible) {
        if (box == null) {
            return;
        }

        box.setVisible(visible);
        box.setManaged(visible);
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

    private String buildErrorDetails(Exception e) {
        String message = e.getClass().getSimpleName();
        if (e.getMessage() != null) {
            message += ": " + e.getMessage();
        }

        Throwable cause = e.getCause();
        if (cause != null) {
            message += "\nCause: " + cause.getClass().getSimpleName();
            if (cause.getMessage() != null) {
                message += ": " + cause.getMessage();
            }
        }

        if (e.getCause() != null && e.getCause().getCause() != null) {
            Throwable root = e.getCause().getCause();
            if (root.getMessage() != null) {
                message += "\nRoot: " + root.getMessage();
            }
        }

        return message;
    }
}
