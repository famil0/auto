package hu.famil.auto;

import java.time.LocalDateTime;

class Trip {
    private String carID;
    private int start;
    private int end;
    private LocalDateTime dateTime;
    private String comment;

    public Trip(String carID, int start, int end, LocalDateTime dateTime, String comment) {
        this.carID = carID;
        this.start = start;
        this.end = end;
        this.dateTime = dateTime;
        this.comment = comment;
    }

    public String getCarID() {
        return this.carID;
    }

    public int getStart() {
        return this.start;
    }

    public int getEnd() {
        return this.end;
    }

    public LocalDateTime getDateTime() {
        return this.dateTime;
    }

    public String getComment() {
        return this.comment;
    }

}
