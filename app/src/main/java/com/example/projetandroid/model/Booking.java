package com.example.projetandroid.model;

/** Modèle : une réservation d'un passager sur un trajet. */
public class Booking {
    public static final String PENDING = "PENDING";
    public static final String ACCEPTED = "ACCEPTED";
    public static final String REFUSED = "REFUSED";
    public static final String CANCELLED = "CANCELLED";

    private long id;
    private long rideId;
    private long passengerId;
    private int seats;
    private String status;
    private String remoteKey; // clé Firebase
    // Champs de jointure
    private String passengerName;
    private String passengerPhone;
    private String rideRoute;
    private String rideDate;
    private long driverId;
    private String passengerEmail;
    private String rideRemoteKey;

    public Booking() { }

    public Booking(long rideId, long passengerId, int seats) {
        this.rideId = rideId; this.passengerId = passengerId; this.seats = seats;
        this.status = PENDING;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getRideId() { return rideId; }
    public void setRideId(long rideId) { this.rideId = rideId; }
    public long getPassengerId() { return passengerId; }
    public void setPassengerId(long passengerId) { this.passengerId = passengerId; }
    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    public String getPassengerPhone() { return passengerPhone; }
    public void setPassengerPhone(String passengerPhone) { this.passengerPhone = passengerPhone; }
    public String getRideRoute() { return rideRoute; }
    public void setRideRoute(String rideRoute) { this.rideRoute = rideRoute; }
    public String getRideDate() { return rideDate; }
    public void setRideDate(String rideDate) { this.rideDate = rideDate; }
    public String getRemoteKey() { return remoteKey; }
    public void setRemoteKey(String remoteKey) { this.remoteKey = remoteKey; }
    public String getPassengerEmail() { return passengerEmail; }
    public void setPassengerEmail(String passengerEmail) { this.passengerEmail = passengerEmail; }
    public String getRideRemoteKey() { return rideRemoteKey; }
    public void setRideRemoteKey(String rideRemoteKey) { this.rideRemoteKey = rideRemoteKey; }
    public long getDriverId() { return driverId; }
    public void setDriverId(long driverId) { this.driverId = driverId; }
}
