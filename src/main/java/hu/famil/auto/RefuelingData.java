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

/** {@link javax.swing.table.TableModel} that stores refueling records and handles their persistence. */
class RefuelingData extends AbstractTableModel {
    private List<Refueling> refuelings = new ArrayList<>();
    private final String[] columnNames = {
        "Date", "Odometer", "Liters", "Price/L", "Paid", "Full Tank", "Comment"
    };

    /**
     * Constructs a {@code RefuelingData} instance, loading persisted records from disk.
     * If no saved file is found, the list starts empty.
     */
    /** Creates an empty RefuelingData without loading any file. Used for testing. */
    RefuelingData(boolean empty) {
        // intentionally empty list
    }

    public RefuelingData() {
        List<Refueling> loaded = loadRefuelings(AppPaths.REFUELINGS_FILE);
        if (loaded != null) {
            this.refuelings = loaded;
        }
    }

    public Refueling getRefuelingAt(int rowIndex) { return refuelings.get(rowIndex); }

    /**
     * Returns all refueling records for the given car, sorted by date ascending.
     *
     * @param carID the car's unique identifier
     * @return a sorted list of matching refueling records
     */
    public List<Refueling> getRefuelingsForCar(String carID) {
        return refuelings.stream()
                .filter(r -> r.getCarID().equals(carID))
                .sorted((a, b) -> {
                    if (a.getDateTime() == null) return 1;
                    if (b.getDateTime() == null) return -1;
                    return a.getDateTime().compareTo(b.getDateTime());
                })
                .collect(Collectors.toList());
    }

    /**
     * Validates and adds a new refueling record.
     *
     * @param r the record to add
     * @return an error message, or an empty string on success
     */
    public String addRefueling(Refueling r) {
        String err = validate(r, null);
        if (!err.isEmpty()) return err;
        refuelings.add(r);
        fireTableDataChanged();
        return "";
    }

    /**
     * Validates and applies updated field values to an existing refueling record.
     *
     * @param r             the record to update
     * @param dateTime      new date/time
     * @param odometer      new odometer reading
     * @param liters        new fuel quantity
     * @param pricePerLiter new unit price
     * @param paidAmount    new total paid
     * @param fullTank      new full-tank flag
     * @param comment       new comment
     * @return an error message, or an empty string on success
     */
    public String updateRefueling(Refueling r, LocalDateTime dateTime, int odometer,
            double liters, double pricePerLiter, double paidAmount, boolean fullTank, String comment) {
        Refueling temp = new Refueling(r.getCarID(), dateTime, odometer,
                liters, pricePerLiter, paidAmount, fullTank, comment);
        String err = validate(temp, r);
        if (!err.isEmpty()) return err;
        r.setDateTime(dateTime);
        r.setOdometer(odometer);
        r.setLiters(liters);
        r.setPricePerLiter(pricePerLiter);
        r.setPaidAmount(paidAmount);
        r.setFullTank(fullTank);
        r.setComment(comment);
        fireTableDataChanged();
        return "";
    }

    /**
     * Removes a single refueling record.
     *
     * @param r the record to delete
     */
    public void deleteRefueling(Refueling r) {
        refuelings.remove(r);
        fireTableDataChanged();
    }

    /**
     * Removes all refueling records belonging to the given car.
     *
     * @param carID the car's unique identifier
     */
    public void deleteRefuelingsByCarID(String carID) {
        refuelings.removeIf(r -> r.getCarID().equals(carID));
        fireTableDataChanged();
    }

    /**
     * Calculates the average fuel consumption in L/100 km for the given car,
     * using consecutive full-tank refueling entries as the baseline.
     * Returns {@code null} if fewer than two full-tank entries exist.
     *
     * @param carID the car's unique identifier
     * @return average consumption in L/100 km, or {@code null} if not computable
     */
    public Double avgConsumption(String carID) {
        List<Refueling> full = getRefuelingsForCar(carID).stream()
                .filter(Refueling::isFullTank)
                .collect(Collectors.toList());
        if (full.size() < 2) return null;
        // sum liters from the second full-tank entry onward; divide by km difference
        double totalLiters = 0;
        for (int i = 1; i < full.size(); i++) totalLiters += full.get(i).getLiters();
        int kmDiff = full.get(full.size() - 1).getOdometer() - full.get(0).getOdometer();
        if (kmDiff <= 0) return null;
        return totalLiters / kmDiff * 100.0;
    }

    /**
     * Validates the fields of a refueling record, including a check that no other
     * refueling of the same car shares the same timestamp or odometer reading.
     *
     * @param r               the record to validate
     * @param excludeRefueling a record to skip during the duplicate check (the one
     *                         being edited), or {@code null} when adding a new record
     * @return an error message, or an empty string if valid
     */
    private String validate(Refueling r, Refueling excludeRefueling) {
        if (r.getDateTime() == null) return "Date is required (yyyy-MM-dd HH:mm).";
        if (r.getOdometer() < 0) return "Odometer cannot be negative.";
        if (r.getLiters() <= 0) return "Liters must be greater than 0.";
        if (r.getPricePerLiter() < 0) return "Price/liter cannot be negative.";
        if (r.getPaidAmount() < 0) return "Paid amount cannot be negative.";

        // reject a refueling that duplicates another one of the same car
        for (Refueling other : refuelings) {
            if (other == excludeRefueling) continue;
            if (!other.getCarID().equals(r.getCarID())) continue;
            if (other.getOdometer() == r.getOdometer()) {
                return "This car already has a refueling at odometer " + r.getOdometer() + ".";
            }
            if (r.getDateTime().equals(other.getDateTime())) {
                return "This car already has a refueling at this date/time.";
            }
        }
        return "";
    }

    /**
     * Serialises the refueling list to the specified file.
     *
     * @param filePath destination file path
     * @throws IOException if the file cannot be written
     */
    public void saveRefuelings(String filePath) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(new File(filePath)))) {
            out.writeObject(this.refuelings);
        }
    }

    /**
     * Deserialises a refueling list from the specified file.
     *
     * @param filePath source file path
     * @return the loaded list, or {@code null} if the file does not exist or cannot be read
     */
    @SuppressWarnings("unchecked")
    public static List<Refueling> loadRefuelings(String filePath) {
        File f = new File(filePath);
        if (!f.exists()) return null;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (List<Refueling>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load refuelings: " + e.getMessage());
            return null;
        }
    }

    @Override public int getRowCount() { return refuelings.size(); }
    @Override public int getColumnCount() { return columnNames.length; }
    @Override public String getColumnName(int column) { return columnNames[column]; }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 1: return Integer.class;
            case 2: case 3: case 4: return Double.class;
            case 5: return Boolean.class;
            default: return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Refueling r = refuelings.get(rowIndex);
        switch (columnIndex) {
            case 0: return DateTimeUtil.format(r.getDateTime());
            case 1: return r.getOdometer();
            case 2: return r.getLiters();
            case 3: return r.getPricePerLiter();
            case 4: return r.getPaidAmount();
            case 5: return r.isFullTank();
            default: return r.getComment();
        }
    }
}
