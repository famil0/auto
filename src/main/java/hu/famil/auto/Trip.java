package hu.famil.auto;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Represents a single driving trip, including odometer readings and timestamps. */
class Trip implements Serializable {
    private String carID;
    private int startKM;
    private int endKM;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String comment;

    /**
     * Creates a new trip record.
     *
     * @param carID         the ID of the car that made the trip
     * @param startKM       odometer reading at the start of the trip
     * @param endKM         odometer reading at the end of the trip
     * @param startDateTime date and time when the trip began
     * @param endDateTime   date and time when the trip ended
     * @param comment       optional free-text note
     */
    public Trip(String carID, int startKM, int endKM,
            LocalDateTime startDateTime, LocalDateTime endDateTime, String comment) {
        this.carID = carID;
        this.startKM = startKM;
        this.endKM = endKM;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.comment = comment;
    }

    public String getCarID() { return carID; }
    public int getStartKM() { return startKM; }
    public int getEndKM() { return endKM; }
    public LocalDateTime getStartDateTime() { return startDateTime; }
    public LocalDateTime getEndDateTime() { return endDateTime; }
    public String getComment() { return comment; }

    public void setStartKM(int startKM) { this.startKM = startKM; }
    public void setEndKM(int endKM) { this.endKM = endKM; }
    public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }
    public void setEndDateTime(LocalDateTime endDateTime) { this.endDateTime = endDateTime; }
    public void setComment(String comment) { this.comment = comment; }

    /** Returns the distance covered during the trip in kilometres. */
    public int distanceKM() { return endKM - startKM; }

    /**
     * Returns the trip duration in hours, or {@code null} if either timestamp is missing
     * or the duration is not positive.
     *
     * @return duration in hours, or {@code null} if not computable
     */
    public Double durationHours() {
        if (startDateTime == null || endDateTime == null) return null;
        long minutes = java.time.Duration.between(startDateTime, endDateTime).toMinutes();
        if (minutes <= 0) return null;
        return minutes / 60.0;
    }

    /**
     * Returns the average speed in km/h, or {@code null} if the duration cannot be calculated.
     *
     * @return average speed in km/h, or {@code null} if not computable
     */
    public Double avgSpeedKmh() {
        Double hours = durationHours();
        if (hours == null || hours == 0) return null;
        return distanceKM() / hours;
    }
}
