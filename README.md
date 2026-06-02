# Airline Management System

A beginner-friendly JavaFX desktop application for managing airline operations with a MySQL backend. This project demonstrates simple object-oriented design, JDBC database interactions, JavaFX user interfaces, and a dual admin/customer experience.

## 🔎 Project Overview

The Airline Management System lets administrators manage flights and customers browse, search, and book available routes. The app is built to be easy to understand for OOP learners while still supporting a real database-driven workflow.

## 🚀 Features

- Admin portal for:
  - Adding new flights
  - Updating flight prices
  - Cancelling flights
  - Viewing available flights
- Customer portal for:
  - Customer signup and login
  - Searching flights by departure and destination
  - Booking flights through a reservation workflow
- Data persistence via MySQL using raw JDBC
- JavaFX FXML user interface with a modern styled layout

## 🧰 Technologies

- Java 17
- JavaFX 17
- MySQL (Connector/J)
- JDBC (raw driver usage)
- FXML + controller-based UI design
- Simple OOP models (`User`, `Passenger`, `Flight`)

## 📁 Project Structure

- `src/` - Java source code
  - `controllers/` - JavaFX controller classes
  - `database/` - JDBC and data management classes
  - `models/` - domain model classes
  - `views/` - FXML UI layouts and styling
- `lib/` - external libraries such as JavaFX and MySQL Connector/J
- `README.md` - project description and setup instructions

## ⚙️ Setup Instructions

1. Install Java 17 and JavaFX 17.
2. Install MySQL and create a database named `airline_db`.
3. Add the required JDBC driver to `lib/` (MySQL Connector/J jar) and ensure JavaFX SDK libraries are included in your classpath.
4. Update the database connection settings in `src/database/DatabaseConnection.java` if needed:
   - URL
   - username
   - password
5. Create the required tables in MySQL, including `flights`, `customers`, and `bookings`.
6. Open the project in Visual Studio Code and run `MainApp.java`.

## ▶️ Run the Application

Start the app by running the `MainApp` class. It loads the login screen from `src/views/LoginView.fxml` and provides access to both admin and customer workflows.

## 📝 Notes

- This project is intended as an educational airline management system rather than a production-ready solution.
- The design emphasizes readability and step-by-step JDBC usage.
- The UI uses JavaFX with FXML controllers and a simple CSS styling file.

## 📌 Recommended Enhancements

- Add password hashing for customer accounts
- Improve booking validation and seat inventory management
- Add reporting views for bookings and sales
- Add input validation and better error handling

Enjoy exploring the system and customizing it for your own airline management learning project!