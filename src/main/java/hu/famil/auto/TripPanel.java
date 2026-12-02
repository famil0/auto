package hu.famil.auto;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.UUID;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import javax.swing.text.AbstractDocument;

class TripPanel extends JPanel {
    private Car selectedCar;
    private JLabel selectedCarLabel = new JLabel();
    private Runnable filter;

    public TripPanel(TripData trips) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JTable tripTable = new JTable(trips);
        tripTable.setFillsViewportHeight(true);

        TableRowSorter<TripData> sorter = new TableRowSorter<>(trips);
        tripTable.setRowSorter(sorter);

        // filters the trips, shows only those that are connected to the selected car by
        // carID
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

        JPanel addPanel = new JPanel(new GridLayout(0, 5));
        JLabel startLabel = new JLabel("Start KM");
        JLabel endLabel = new JLabel("End KM");
        JLabel dateLabel = new JLabel("Date");
        JLabel commentLabel = new JLabel("Comment");
        addPanel.add(startLabel);
        addPanel.add(endLabel);
        addPanel.add(dateLabel);
        addPanel.add(commentLabel);
        addPanel.add(new JLabel());

        JTextField start = new JTextField();
        ((AbstractDocument) start.getDocument()).setDocumentFilter(new NumericFilter());
        JTextField end = new JTextField();
        ((AbstractDocument) end.getDocument()).setDocumentFilter(new NumericFilter());
        JTextField date = new JTextField();
        JTextField comment = new JTextField();
        addPanel.add(start);
        addPanel.add(end);
        addPanel.add(date);
        addPanel.add(comment);

        JButton addBtn = new JButton("Add Trip");
        addBtn.addActionListener(e -> {
            trips.addTrip(
                    new Trip(selectedCar.getID(), Integer.parseInt(start.getText().equals("") ? "-1" : start.getText()),
                            Integer.parseInt(end.getText().equals("") ? "-1" : end.getText()), LocalDateTime.now(),
                            comment.getText()));
        });
        addPanel.add(addBtn);

        add(addPanel);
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
