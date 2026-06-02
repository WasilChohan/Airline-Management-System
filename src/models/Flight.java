package models;

public class Flight {
    private int id;
    private String flightNumber;
    private String originCity;
    private String originCountry;
    private String destinationCity;
    private String destinationCountry;
    private double price;
    private int seats;
    private String status;
    private String scheduleType;
    private String scheduleDetail;

    public Flight() {
        // Default constructor for simple object creation.
    }

    public Flight(int id, String flightNumber, String originCity, String originCountry,
                  String destinationCity, String destinationCountry, double price,
                  int seats, String status, String scheduleType, String scheduleDetail) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.originCity = originCity;
        this.originCountry = originCountry;
        this.destinationCity = destinationCity;
        this.destinationCountry = destinationCountry;
        this.price = price;
        this.seats = seats;
        this.status = status;
        this.scheduleType = scheduleType;
        this.scheduleDetail = scheduleDetail;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }

    public String getOriginCity() {
        return originCity;
    }

    public void setOriginCity(String originCity) {
        this.originCity = originCity;
    }

    public String getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(String originCountry) {
        this.originCountry = originCountry;
    }

    public String getDestinationCity() {
        return destinationCity;
    }

    public void setDestinationCity(String destinationCity) {
        this.destinationCity = destinationCity;
    }

    public String getDestinationCountry() {
        return destinationCountry;
    }

    public void setDestinationCountry(String destinationCountry) {
        this.destinationCountry = destinationCountry;
    }

    public String getOriginLabel() {
        return formatLocation(originCity, originCountry);
    }

    public String getDestinationLabel() {
        return formatLocation(destinationCity, destinationCountry);
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int seats) {
        this.seats = seats;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getScheduleType() {
        return scheduleType;
    }

    public void setScheduleType(String scheduleType) {
        this.scheduleType = scheduleType;
    }

    public String getScheduleDetail() {
        return scheduleDetail;
    }

    public void setScheduleDetail(String scheduleDetail) {
        this.scheduleDetail = scheduleDetail;
    }

    public String getScheduleLabel() {
        if (scheduleType == null || scheduleType.isEmpty()) {
            return scheduleDetail;
        }

        if (scheduleDetail == null || scheduleDetail.isEmpty()) {
            return scheduleType;
        }

        return scheduleType + " - " + scheduleDetail;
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
}
