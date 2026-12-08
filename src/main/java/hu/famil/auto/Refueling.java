package hu.famil.auto;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Represents a single refueling event for a car. */
class Refueling implements Serializable {
    private String carID;
    private LocalDateTime dateTime;
    private int odometer;
    private double liters;
    private double pricePerLiter;
    private double paidAmount;
    private boolean fullTank;
    private String comment;

    /**
     * Creates a new refueling record.
     *
     * @param carID        the ID of the car that was refueled
     * @param dateTime     date and time of the refueling
     * @param odometer     odometer reading at refueling time (km)
     * @param liters       amount of fuel added (litres)
     * @param pricePerLiter unit price of the fuel
     * @param paidAmount   total amount paid
     * @param fullTank     {@code true} if the tank was filled to capacity
     * @param comment      optional free-text note
     */
    public Refueling(String carID, LocalDateTime dateTime, int odometer,
            double liters, double pricePerLiter, double paidAmount,
            boolean fullTank, String comment) {
        this.carID = carID;
        this.dateTime = dateTime;
        this.odometer = odometer;
        this.liters = liters;
        this.pricePerLiter = pricePerLiter;
        this.paidAmount = paidAmount;
        this.fullTank = fullTank;
        this.comment = comment;
    }

    public String getCarID() { return carID; }
    public LocalDateTime getDateTime() { return dateTime; }
    public int getOdometer() { return odometer; }
    public double getLiters() { return liters; }
    public double getPricePerLiter() { return pricePerLiter; }
    public double getPaidAmount() { return paidAmount; }
    public boolean isFullTank() { return fullTank; }
    public String getComment() { return comment; }

    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public void setOdometer(int odometer) { this.odometer = odometer; }
    public void setLiters(double liters) { this.liters = liters; }
    public void setPricePerLiter(double pricePerLiter) { this.pricePerLiter = pricePerLiter; }
    public void setPaidAmount(double paidAmount) { this.paidAmount = paidAmount; }
    public void setFullTank(boolean fullTank) { this.fullTank = fullTank; }
    public void setComment(String comment) { this.comment = comment; }
}
