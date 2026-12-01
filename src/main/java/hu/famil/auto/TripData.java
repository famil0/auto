package hu.famil.auto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

class TripData extends AbstractTableModel {
    private List<Trip> trips = new ArrayList<>();
    private final String[] columnNames = { "Start KM", "End KM", "Date", "Comment" };

    public TripData() {
        this.trips.add(new Trip("123abc", 0, 37, LocalDateTime.now(), "very interesting comment this is"));
        this.trips.add(new Trip("456def", 37, 42, LocalDateTime.now(), ""));
    }

    public Trip getTripAt(int rowIndex) {
        return this.trips.get(rowIndex);
    }

    public void deleteTrip(Trip t) {
        trips.remove(t);
    }

    public void deleteTripsByCarID(String carID) {
       trips.removeIf(t -> t.getCarID().equals(carID));
    }

    @Override
    public int getRowCount() {
        return this.trips.size();
    }

    @Override
    public int getColumnCount() {
        return this.columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return this.columnNames[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        switch (columnIndex) {
            case 2:
                return LocalDateTime.class;
            default:
                return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Trip trip = trips.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return trip.getStart();
            case 1:
                return trip.getEnd();
            case 2:
                return trip.getDateTime();
            default:
                return trip.getComment();
        }
    }
}
