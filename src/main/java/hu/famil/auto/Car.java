package hu.famil.auto;

public class Car {
    private String licensePlate;
    private String brand;
    private String type;
    private int year;
    private int startingKM;

    public Car(String licensePlate, String brand, String type, int year, int startingKM) {
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.type = type;
        this.year = year;
        this.startingKM = startingKM;
    }

    public String getBrand() {
        return this.brand;
    }

    public String getType() {
        return this.type;
    }

    public int getYear() {
        return this.year;
    }

    public int getStartingKM() {
        return this.startingKM;
    }

    public String getLicensePlate() {
        return this.licensePlate;
    }

    @Override 
    public String toString() {
        return this.brand + " - " + this.type + " - " + this.year + " - " + " - " + this.licensePlate + "; starting at: " + this.startingKM + " km.";
    }
}
