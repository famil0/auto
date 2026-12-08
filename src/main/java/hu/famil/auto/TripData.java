package hu.famil.auto;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.table.AbstractTableModel;

/** {@link javax.swing.table.TableModel} that stores trip records and handles their persistence. */
class TripData extends AbstractTableModel {
    private List<Trip> trips = new ArrayList<>();
    private final String[] columnNames = {
        "Start KM", "End KM", "Distance", "Start Time", "End Time", "Avg Speed", "Comment"
    };

    /**
     * Constructs a {@code TripData} instance, loading persisted records from disk.
     * If no saved file is found, the list starts empty.
     */
    /** Creates an empty TripData without loading any file. Used for testing. */
    TripData(boolean empty) {
        // intentionally empty list
    }

    public TripData() {
        List<Trip> loaded = loadTrips(AppPaths.TRIPS_FILE);
        if (loaded != null) {
            this.trips = loaded;
        }
    }

    public Trip getTripAt(int rowIndex) { return trips.get(rowIndex); }

    /**
     * Returns all trips for the given car, sorted by start date ascending.
     *
     * @param carID the car's unique identifier
     * @return a sorted list of matching trip records
     */
    public List<Trip> getTripsForCar(String carID) {
        return trips.stream()
                .filter(t -> t.getCarID().equals(carID))
                .sorted((a, b) -> {
                    if (a.getStartDateTime() == null) return 1;
                    if (b.getStartDateTime() == null) return -1;
                    return a.getStartDateTime().compareTo(b.getStartDateTime());
                })
                .collect(Collectors.toList());
    }

    /**
     * Returns the highest end-odometer value among all trips for the given car,
     * or {@code null} if no trips exist.
     *
     * @param carID the car's unique identifier
     * @return the last recorded end odometer value, or {@code null}
     */
    public Integer getLastEndKM(String carID) {
        return getTripsForCar(carID).stream()
                .mapToInt(Trip::getEndKM)
                .max()
                .isPresent()
                ? getTripsForCar(carID).stream().mapToInt(Trip::getEndKM).max().getAsInt()
                : null;
    }

    /**
     * Validates and adds a new trip.
     *
     * @param t the trip to add
     * @return an error message, or an empty string on success
     */
    public String addTrip(Trip t) {
        String err = validate(t, null);
        if (!err.isEmpty()) return err;
        trips.add(t);
        fireTableDataChanged();
        return "";
    }

    /**
     * Validates and applies updated field values to an existing trip.
     *
     * @param t       the trip to update
     * @param startKM new start odometer value
     * @param endKM   new end odometer value
     * @param startDT new start date/time
     * @param endDT   new end date/time
     * @param comment new comment
     * @return an error message, or an empty string on success
     */
    public String updateTrip(Trip t, int startKM, int endKM,
            LocalDateTime startDT, LocalDateTime endDT, String comment) {
        Trip temp = new Trip(t.getCarID(), startKM, endKM, startDT, endDT, comment);
        String err = validate(temp, t);
        if (!err.isEmpty()) return err;
        t.setStartKM(startKM);
        t.setEndKM(endKM);
        t.setStartDateTime(startDT);
        t.setEndDateTime(endDT);
        t.setComment(comment);
        fireTableDataChanged();
        return "";
    }

    /**
     * Removes a single trip.
     *
     * @param t the trip to delete
     */
    public void deleteTrip(Trip t) {
        trips.remove(t);
        fireTableDataChanged();
    }

    /**
     * Removes all trips belonging to the given car.
     *
     * @param carID the car's unique identifier
     */
    public void deleteTripsByCarID(String carID) {
        trips.removeIf(t -> t.getCarID().equals(carID));
        fireTableDataChanged();
    }

    /**
     * Validates the fields of a trip record, including a check that neither its
     * time interval nor its odometer (km) range overlaps any existing trip of the same car.
     *
     * @param t           the trip to validate
     * @param excludeTrip a trip to skip during the overlap check (the one being
     *                    edited), or {@code null} when adding a new trip
     * @return an error message, or an empty string if valid
     */
    private String validate(Trip t, Trip excludeTrip) {
        if (t.getStartKM() < 0) return "Start KM cannot be negative.";
        if (t.getEndKM() < 0) return "End KM cannot be negative.";
        if (t.getEndKM() < t.getStartKM()) return "End KM cannot be less than Start KM.";
        if (t.getStartDateTime() == null) return "Start time is required (yyyy-MM-dd HH:mm).";
        if (t.getEndDateTime() == null) return "End time is required (yyyy-MM-dd HH:mm).";
        if (!t.getEndDateTime().isAfter(t.getStartDateTime()))
            return "End time must be after Start time.";

        // reject trips whose interval overlaps another trip of the same car,
        // checked both on the time axis and on the odometer (km) axis
        for (Trip other : trips) {
            if (other == excludeTrip) continue;
            if (!other.getCarID().equals(t.getCarID())) continue;

            // km interval overlap: [aStart,aEnd] and [bStart,bEnd] overlap iff
            // aStart < bEnd and bStart < aEnd
            if (t.getStartKM() < other.getEndKM() && other.getStartKM() < t.getEndKM()) {
                return "This trip's km range overlaps an existing trip for this car.";
            }

            // time interval overlap (only when both trips have both timestamps)
            if (other.getStartDateTime() == null || other.getEndDateTime() == null) continue;
            if (t.getStartDateTime().isBefore(other.getEndDateTime())
                    && other.getStartDateTime().isBefore(t.getEndDateTime())) {
                return "This trip's time interval overlaps an existing trip for this car.";
            }
        }
        return "";
    }

    /**
     * Serialises the trip list to the specified file.
     *
     * @param filePath destination file path
     * @throws IOException if the file cannot be written
     */
    public void saveTrips(String filePath) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(new File(filePath)))) {
            out.writeObject(this.trips);
        }
    }

    /**
     * Deserialises a trip list from the specified file.
     *
     * @param filePath source file path
     * @return the loaded list, or {@code null} if the file does not exist or cannot be read
     */
    @SuppressWarnings("unchecked")
    public static List<Trip> loadTrips(String filePath) {
        File f = new File(filePath);
        if (!f.exists()) return null;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (List<Trip>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load trips: " + e.getMessage());
            return null;
        }
    }

    @Override public int getRowCount() { return trips.size(); }
    @Override public int getColumnCount() { return columnNames.length; }
    @Override public String getColumnName(int column) { return columnNames[column]; }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 0: case 1: case 2: return Integer.class;
            default: return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Trip t = trips.get(rowIndex);
        switch (columnIndex) {
            case 0: return t.getStartKM();
            case 1: return t.getEndKM();
            case 2: return t.distanceKM();
            case 3: return DateTimeUtil.format(t.getStartDateTime());
            case 4: return DateTimeUtil.format(t.getEndDateTime());
            case 5: {
                Double spd = t.avgSpeedKmh();
                return spd == null ? "–" : String.format("%.1f km/h", spd);
            }
            default: return t.getComment();
        }
    }
}
