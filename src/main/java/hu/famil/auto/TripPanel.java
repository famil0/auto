package hu.famil.auto;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDateTime;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import javax.swing.text.AbstractDocument;

/** Panel for browsing, adding, editing, and deleting trips for the selected car. */
class TripPanel extends JPanel {

    private static final int FORM_HEIGHT = 50;
    private Car selectedCar;
    private Trip selectedTrip;
    private final TripData trips;
    private final TripsSidePanel sidePanel;
    private final JLabel selectedCarLabel = new JLabel("No car selected.");
    private final JTextField startKMField = new JTextField();
    private final JButton saveBtn = new JButton("Add Trip");
    private Runnable applyFilter;

    /**
     * Builds the trip panel.
     *
     * @param trips     the trip data model
     * @param sidePanel the side statistics panel to refresh after changes
     */
    public TripPanel(TripData trips, TripsSidePanel sidePanel) {
        this.trips = trips;
        this.sidePanel = sidePanel;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        selectedCarLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTable tripTable = new JTable(trips);
        tripTable.setFillsViewportHeight(true);

        TableRowSorter<TripData> sorter = new TableRowSorter<>(trips);
        tripTable.setRowSorter(sorter);

        tripTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int viewRow = tripTable.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = tripTable.convertRowIndexToModel(viewRow);
                this.selectedTrip = trips.getTripAt(modelRow);
            } else {
                this.selectedTrip = null;
            }
        });

        // date range pickers for the period filter
        DateTimePicker filterFrom = new DateTimePicker();
        DateTimePicker filterTo   = new DateTimePicker();
        // start unfiltered: widest possible range so every trip is shown
        filterFrom.setLocalDateTime(LocalDateTime.of(1900, 1, 1, 0, 0));
        filterTo.setLocalDateTime(LocalDateTime.of(2100, 12, 31, 23, 59));

        applyFilter = () -> sorter.setRowFilter(new RowFilter<TripData, Integer>() {
            @Override
            public boolean include(Entry<? extends TripData, ? extends Integer> entry) {
                Trip t = trips.getTripAt(entry.getIdentifier());
                if (!t.getCarID().equals(selectedCar == null ? null : selectedCar.getID())) return false;
                LocalDateTime start = t.getStartDateTime();
                if (start == null) return true;
                return !start.isBefore(filterFrom.getLocalDateTime())
                        && !start.isAfter(filterTo.getLocalDateTime());
            }
        });
        applyFilter.run();

        JScrollPane scrollPane = new JScrollPane(tripTable);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(selectedCarLabel);

        // period filter row
        JPanel filterPanel = new JPanel(new GridLayout(0, 3));
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, FORM_HEIGHT));
        filterPanel.add(new JLabel("From"));
        filterPanel.add(new JLabel("To"));
        filterPanel.add(new JLabel());
        filterPanel.add(filterFrom);
        filterPanel.add(filterTo);
        JButton clearFilterBtn = new JButton("Clear filter");
        clearFilterBtn.addActionListener(e -> {
            filterFrom.setLocalDateTime(LocalDateTime.of(1900, 1, 1, 0, 0));
            filterTo.setLocalDateTime(LocalDateTime.of(2100, 12, 31, 23, 59));
            applyFilter.run();
        });
        filterPanel.add(clearFilterBtn);
        add(filterPanel);

        JButton applyFilterBtn = new JButton("Apply filter");
        applyFilterBtn.addActionListener(e -> applyFilter.run());
        JPanel applyFilterPanel = new JPanel();
        applyFilterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        applyFilterPanel.add(applyFilterBtn);
        add(applyFilterPanel);

        add(scrollPane);

        // form fields
        JTextField endKMField      = new JTextField();
        DateTimePicker startSpinner = new DateTimePicker();
        DateTimePicker endSpinner   = new DateTimePicker();
        JTextField commentField    = new JTextField();

        ((AbstractDocument) startKMField.getDocument()).setDocumentFilter(new NumericFilter());
        ((AbstractDocument) endKMField.getDocument()).setDocumentFilter(new NumericFilter());

        // bottom panel with Unselect / Edit / Delete buttons
        JPanel bottomPanel = new JPanel();
        bottomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton unselectBtn = new JButton("Unselect");
        unselectBtn.addActionListener(e -> {
            tripTable.clearSelection();
            saveBtn.setText("Add Trip");
        });

        JButton editBtn = new JButton("Edit Trip");
        editBtn.addActionListener(e -> {
            if (selectedTrip == null) { JOptionPane.showMessageDialog(this, "No trip selected."); return; }
            startKMField.setText(String.valueOf(selectedTrip.getStartKM()));
            endKMField.setText(String.valueOf(selectedTrip.getEndKM()));
            startSpinner.setLocalDateTime(selectedTrip.getStartDateTime());
            endSpinner.setLocalDateTime(selectedTrip.getEndDateTime());
            commentField.setText(selectedTrip.getComment());
            saveBtn.setText("Save Changes");
        });

        JButton deleteBtn = new JButton("Delete Trip");
        deleteBtn.addActionListener(e -> {
            if (selectedTrip == null) { JOptionPane.showMessageDialog(this, "No trip selected."); return; }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this trip?",
                    "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            trips.deleteTrip(selectedTrip);
            tripTable.clearSelection();
            selectedTrip = null;
            sidePanel.refresh();
        });

        bottomPanel.add(unselectBtn);
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        add(bottomPanel);

        // form row 1: km fields + comment
        JPanel kmPanel = new JPanel(new GridLayout(0, 3));
        kmPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        kmPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, FORM_HEIGHT));
        kmPanel.add(new JLabel("Start KM"));
        kmPanel.add(new JLabel("End KM"));
        kmPanel.add(new JLabel("Comment"));
        kmPanel.add(startKMField);
        kmPanel.add(endKMField);
        kmPanel.add(commentField);
        add(kmPanel);

        // form row 2: time pickers
        JPanel timePanel = new JPanel(new GridLayout(0, 2));
        timePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        timePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, FORM_HEIGHT));
        timePanel.add(new JLabel("Start time"));
        timePanel.add(new JLabel("End time"));
        timePanel.add(startSpinner);
        timePanel.add(endSpinner);
        add(timePanel);

        JPanel saveBtnPanel = new JPanel();
        saveBtnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtnPanel.add(saveBtn);
        add(saveBtnPanel);

        saveBtn.addActionListener(e -> {
            if (selectedCar == null) { JOptionPane.showMessageDialog(this, "No car selected."); return; }

            int startKM = startKMField.getText().isBlank() ? -1 : Integer.parseInt(startKMField.getText());
            int endKM   = endKMField.getText().isBlank()   ? -1 : Integer.parseInt(endKMField.getText());

            String err;
            if (saveBtn.getText().equals("Save Changes") && selectedTrip != null) {
                err = trips.updateTrip(selectedTrip, startKM, endKM,
                        startSpinner.getLocalDateTime(), endSpinner.getLocalDateTime(),
                        commentField.getText());
                if (!err.isEmpty()) { JOptionPane.showMessageDialog(this, err); return; }
                saveBtn.setText("Add Trip");
                tripTable.clearSelection();
                selectedTrip = null;
            } else {
                err = trips.addTrip(new Trip(selectedCar.getID(), startKM, endKM,
                        startSpinner.getLocalDateTime(), endSpinner.getLocalDateTime(),
                        commentField.getText()));
                if (!err.isEmpty()) { JOptionPane.showMessageDialog(this, err); return; }
                prefillStartKM();
            }
            endKMField.setText("");
            commentField.setText("");
            sidePanel.refresh();
        });
    }

    /**
     * Switches the active car filter, updates the label, re-applies the row filter,
     * and pre-fills the start KM field.
     *
     * @param car the newly selected car, or {@code null} to clear the selection
     */
    public void setSelectedCar(Car car) {
        this.selectedCar = car;
        selectedCarLabel.setText(car == null ? "No car selected." : "Selected: " + car);
        applyFilter.run();
        prefillStartKM();
    }

    /**
     * Pre-fills the start KM field with the car's last recorded end odometer value,
     * or the car's starting KM if no trips exist yet.
     */
    private void prefillStartKM() {
        if (selectedCar == null) { startKMField.setText(""); return; }
        Integer last = trips.getLastEndKM(selectedCar.getID());
        startKMField.setText(last != null ? String.valueOf(last) : String.valueOf(selectedCar.getStartingKM()));
    }
}
