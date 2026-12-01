package hu.famil.auto;

import java.awt.BorderLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;

class TripPanel extends JPanel {
    private Car selectedCar;
    private JLabel selectedCarLabel = new JLabel();
    private Runnable filter;

    public TripPanel(TripData trips) {
        setLayout(new BorderLayout());

        JTable tripTable = new JTable(trips);
        tripTable.setFillsViewportHeight(true);

        TableRowSorter<TripData> sorter = new TableRowSorter<>(trips);
        tripTable.setRowSorter(sorter);

        filter = () -> {
            sorter.setRowFilter(new RowFilter<TripData, Integer>() {
                @Override
                public boolean include(Entry<? extends TripData, ? extends Integer> entry) {
                    int modelRow = entry.getIdentifier();
                    Trip trip = trips.getTripAt(modelRow);

                    String carID = trip.getCarID();
                    return carID.equals(selectedCar == null ? null : selectedCar.getID());
                }
            });
        };
        filter.run();

        JScrollPane scrollPane = new JScrollPane(tripTable);

        add(selectedCarLabel, BorderLayout.NORTH);
        add(scrollPane);
    }

    public void setSelectedCar(Car car) {
        this.selectedCar = car;
        if (car == null) {
            this.selectedCarLabel.setText("No car has been selected!");
        } else {
            this.selectedCarLabel.setText("Selected car: " + car.toString());
        }
        this.filter.run();
    }
}
