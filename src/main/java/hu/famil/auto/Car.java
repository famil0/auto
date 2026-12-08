package hu.famil.auto;

import java.io.Serializable;

/** Represents a single car with identity, descriptive, and odometer data. */
public class Car implements Serializable {
    private String id;
    private String licensePlate;
    private String brand;
    private String type;
    private int year;
    private int startingKM;

    /**
     * Creates a new Car with all required fields.
     *
     * @param id           unique identifier for the car
     * @param brand        manufacturer name (e.g. "Opel")
     * @param type         model name (e.g. "Zafira")
     * @param year         year of manufacture
     * @param licensePlate registration plate string
     * @param startingKM   odometer reading at the time the car was added
     */
    public Car(String id, String brand, String type, int year, String licensePlate, int startingKM) {
        this.id = id;
        this.brand = brand;
        this.type = type;
        this.year = year;
        this.licensePlate = licensePlate;
        this.startingKM = startingKM;
    }

    public String getID() { return this.id; }
    public String getBrand() { return this.brand; }
    public String getType() { return this.type; }
    public int getYear() { return this.year; }
    public int getStartingKM() { return this.startingKM; }
    public String getLicensePlate() { return this.licensePlate; }

    public void setBrand(String brand) { this.brand = brand; }
    public void setType(String type) { this.type = type; }
    public void setYear(int year) { this.year = year; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }
    public void setStartingKM(int startingKM) { this.startingKM = startingKM; }

    /** Returns a human-readable label used in combo boxes and dialogs. */
    @Override
    public String toString() {
        return this.brand + " " + this.type + " (" + this.year + ") – " + this.licensePlate;
    }
}
