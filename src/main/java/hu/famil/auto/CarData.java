package hu.famil.auto;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

/** {@link javax.swing.table.TableModel} that stores the list of cars and handles their persistence. */
public class CarData extends AbstractTableModel {
    private List<Car> cars = new ArrayList<>();
    private final String[] columnNames = { "Brand", "Type", "Year", "License Plate", "Starting KM", "Current KM" };

    // References to trips and refuelings for current odometer calculation
    private TripData trips;
    private RefuelingData refuelings;

    /**
     * Constructs a {@code CarData} instance, loading persisted cars from disk.
     * If no saved file exists, two default sample cars are added.
     */
    /** Creates an empty CarData without loading any file. Used for testing. */
    CarData(boolean empty) {
        // intentionally empty list
    }

    public CarData() {
        List<Car> loaded = loadCars(AppPaths.CARS_FILE);
        if (loaded != null) {
            this.cars = loaded;
        }
    }

    /**
     * Late-binds the trip and refueling data sources needed for current odometer calculation,
     * avoiding circular constructor dependencies.
     *
     * @param trips      the trip data source
     * @param refuelings the refueling data source
     */
    public void setDependencies(TripData trips, RefuelingData refuelings) {
        this.trips = trips;
        this.refuelings = refuelings;
    }

    /**
     * Returns the highest recorded odometer value for the given car,
     * derived from its starting KM, trip end values, and refueling odometer readings.
     *
     * @param car the car to query
     * @return the current estimated odometer reading in km
     */
    public int getCurrentKM(Car car) {
        int max = car.getStartingKM();
        if (trips != null) {
            for (int i = 0; i < trips.getRowCount(); i++) {
                Trip t = trips.getTripAt(i);
                if (t.getCarID().equals(car.getID())) {
                    if (t.getEndKM() > max) max = t.getEndKM();
                }
            }
        }
        if (refuelings != null) {
            for (int i = 0; i < refuelings.getRowCount(); i++) {
                Refueling r = refuelings.getRefuelingAt(i);
                if (r.getCarID().equals(car.getID())) {
                    if (r.getOdometer() > max) max = r.getOdometer();
                }
            }
        }
        return max;
    }

    /**
     * Validates and adds a new car.
     *
     * @param newCar the car to add
     * @return an error message, or an empty string on success
     */
    public String addCar(Car newCar) {
        String err = validate(newCar, null);
        if (!err.isEmpty()) return err;
        cars.add(newCar);
        fireTableDataChanged();
        return "";
    }

    /**
     * Validates and applies updated field values to an existing car.
     *
     * @param car          the car to update
     * @param brand        new brand name
     * @param type         new model name
     * @param year         new manufacture year
     * @param licensePlate new license plate
     * @param startingKM   new starting odometer value
     * @return an error message, or an empty string on success
     */
    public String updateCar(Car car, String brand, String type, int year, String licensePlate, int startingKM) {
        Car temp = new Car(car.getID(), brand, type, year, licensePlate, startingKM);
        String err = validate(temp, car);
        if (!err.isEmpty()) return err;
        car.setBrand(brand);
        car.setType(type);
        car.setYear(year);
        car.setLicensePlate(licensePlate);
        car.setStartingKM(startingKM);
        fireTableDataChanged();
        return "";
    }

    /**
     * Removes a car from the list.
     *
     * @param car the car to delete
     */
    public void deleteCar(Car car) {
        cars.remove(car);
        fireTableDataChanged();
    }

    public Car getCarAt(int index) {
        return cars.get(index);
    }

    /** Returns a snapshot of all cars. */
    public List<Car> getAllCars() {
        return new ArrayList<>(cars);
    }

    /**
     * Validates the car's fields and checks for duplicate license plates.
     * When {@code existingCar} is non-null it is excluded from the duplicate check
     * (used during edit operations).
     *
     * @param car         the car to validate
     * @param existingCar the car being replaced, or {@code null} for new additions
     * @return an error message, or an empty string if valid
     */
    private String validate(Car car, Car existingCar) {
        if (car.getBrand().isBlank()) return "Brand is required.";
        if (car.getType().isBlank()) return "Type is required.";
        if (car.getYear() < 1900 || car.getYear() > 2100) return "Year must be between 1900 and 2100.";
        if (car.getLicensePlate().isBlank()) return "License plate is required.";
        if (car.getStartingKM() < 0) return "Starting KM cannot be negative.";
        for (Car c : cars) {
            if (c == existingCar) continue; // skip self during edit
            if (c.getLicensePlate().equalsIgnoreCase(car.getLicensePlate())) {
                return "License plate already exists: " + car.getLicensePlate();
            }
        }
        return "";
    }

    /**
     * Serialises the car list to the specified file.
     *
     * @param filePath destination file path
     * @throws IOException if the file cannot be written
     */
    public void saveCars(String filePath) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(new File(filePath)))) {
            out.writeObject(this.cars);
        }
    }

    /**
     * Deserialises a car list from the specified file.
     *
     * @param filePath source file path
     * @return the loaded list, or {@code null} if the file does not exist or cannot be read
     */
    @SuppressWarnings("unchecked")
    public static List<Car> loadCars(String filePath) {
        File f = new File(filePath);
        if (!f.exists()) return null;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (List<Car>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load cars: " + e.getMessage());
            return null;
        }
    }

    @Override public int getRowCount() { return cars.size(); }
    @Override public int getColumnCount() { return columnNames.length; }
    @Override public String getColumnName(int column) { return columnNames[column]; }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 2: return Integer.class;
            case 4: return Integer.class;
            case 5: return Integer.class;
            default: return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Car car = cars.get(rowIndex);
        switch (columnIndex) {
            case 0: return car.getBrand();
            case 1: return car.getType();
            case 2: return car.getYear();
            case 3: return car.getLicensePlate();
            case 4: return car.getStartingKM();
            case 5: return getCurrentKM(car);
            default: return "";
        }
    }
}
