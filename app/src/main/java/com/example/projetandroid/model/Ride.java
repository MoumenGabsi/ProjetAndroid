package com.example.projetandroid.model;

/** Modèle : un trajet proposé par un conducteur. */
public class Ride {
    private long id;
    private long driverId;
    private String departure;
    private String destination;
    private String date;
    private String time;
    private int seatsTotal;
    private int seatsLeft;
    private double price;
    private String remoteKey; // clé Firebase
    // Champs issus d'une jointure (non stockés dans la table rides)
    private String driverName;
    private String driverEmail;
    private String driverPhone;

    public Ride() { }

    public Ride(long driverId, String departure, String destination, String date,
                String time, int seats, double price) {
        this.driverId = driverId; this.departure = departure; this.destination = destination;
        this.date = date; this.time = time; this.seatsTotal = seats; this.seatsLeft = seats;
        this.price = price;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getDriverId() { return driverId; }
    public void setDriverId(long driverId) { this.driverId = driverId; }
    public String getDeparture() { return departure; }
    public void setDeparture(String departure) { this.departure = departure; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public int getSeatsTotal() { return seatsTotal; }
    public void setSeatsTotal(int seatsTotal) { this.seatsTotal = seatsTotal; }
    public int getSeatsLeft() { return seatsLeft; }
    public void setSeatsLeft(int seatsLeft) { this.seatsLeft = seatsLeft; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getRemoteKey() { return remoteKey; }
    public void setRemoteKey(String remoteKey) { this.remoteKey = remoteKey; }
    public String getDriverEmail() { return driverEmail; }
    public void setDriverEmail(String driverEmail) { this.driverEmail = driverEmail; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }

    public String getRoute() { return departure + " → " + destination; }
}
