package models;

public class Passenger extends User {
    public Passenger() {
        // Default constructor for simple object creation.
        super();
    }

    public Passenger(int id, String name, String email) {
        // Pass the basic user fields to the parent class.
        super(id, name, email);
    }
}
