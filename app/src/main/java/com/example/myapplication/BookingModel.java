package com.example.myapplication;

public class BookingModel {
    private String bookingId;
    private String passengerName;
    private String route;
    private String flightClass;
    private int passengerCount;
    private boolean extraBaggage;
    private int totalPrice;
    public BookingModel() {}
    public BookingModel(String bookingId, String passengerName, String route, String flightClass, int passengerCount, boolean extraBaggage, int totalPrice) {
        this.bookingId = bookingId;
        this.passengerName = passengerName;
        this.route = route;
        this.flightClass = flightClass;
        this.passengerCount = passengerCount;
        this.extraBaggage = extraBaggage;
        this.totalPrice = totalPrice;
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public String getFlightClass() { return flightClass; }
    public void setFlightClass(String flightClass) { this.flightClass = flightClass; }

    public int getPassengerCount() { return passengerCount; }
    public void setPassengerCount(int passengerCount) { this.passengerCount = passengerCount; }

    public boolean isExtraBaggage() { return extraBaggage; }
    public void setExtraBaggage(boolean extraBaggage) { this.extraBaggage = extraBaggage; }

    public int getTotalPrice() { return totalPrice; }
    public void setTotalPrice(int totalPrice) { this.totalPrice = totalPrice; }
}