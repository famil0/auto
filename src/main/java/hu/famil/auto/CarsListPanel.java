package hu.famil.auto;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.UUID;
import java.util.function.Consumer;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;

/** Panel that displays the full car list in a table and provides add, edit, and delete operations. */
class CarsListPanel extends JPanel {

    private static final int FORM_HEIGHT = 50;
    private Car selectedCar;

    /**
     * Builds the cars-list panel.
     *
     * @param cars           the car data model
     * @param trips          the trip data model, used for cascade-delete
     * @param refuelings     the refueling data model, used for cascade-delete
     * @param sidePanel      the side statistics panel to refresh after changes
     * @param onCarSelected  callback invoked whenever the table selection changes;
     *                       receives the newly selected {@link Car}, or {@code null} when deselected
     */
    public CarsListPanel(CarData cars, TripData trips, RefuelingData refuelings,
            CarsSidePanel sidePanel, Consumer<Car> onCarSelected) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JTable carsTable = new JTable(cars);
        carsTable.setFillsViewportHeight(true);

        carsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int viewRow = carsTable.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = carsTable.convertRowIndexToModel(viewRow);
                this.selectedCar = cars.getCarAt(modelRow);
            } else {
                this.selectedCar = null;
            }
            onCarSelected.accept(this.selectedCar);
        });

        JScrollPane scrollPane = new JScrollPane(carsTable);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(scrollPane);

        // form fields (defined here so the action buttons can access them)
        JTextField brandField = new JTextField();
        JTextField typeField = new JTextField();
        JTextField yearField = new JTextField();
        ((AbstractDocument) yearField.getDocument()).setDocumentFilter(new NumericFilter());
        JTextField licensePlateField = new JTextField();
        JTextField startingKMField = new JTextField();
        ((AbstractDocument) startingKMField.getDocument()).setDocumentFilter(new NumericFilter());
        JButton saveBtn = new JButton("Add Car");

        // bottom panel with Unselect / Edit / Delete buttons
        JPanel bottomPanel = new JPanel();
        bottomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton unselectBtn = new JButton("Unselect");
        unselectBtn.addActionListener(e -> {
            carsTable.clearSelection();
            saveBtn.setText("Add Car");
        });

        JButton editBtn = new JButton("Edit Car");
        editBtn.addActionListener(e -> {
            if (selectedCar == null) { JOptionPane.showMessageDialog(this, "No car selected."); return; }
            brandField.setText(selectedCar.getBrand());
            typeField.setText(selectedCar.getType());
            yearField.setText(String.valueOf(selectedCar.getYear()));
            licensePlateField.setText(selectedCar.getLicensePlate());
            startingKMField.setText(String.valueOf(selectedCar.getStartingKM()));
            saveBtn.setText("Save Changes");
        });

        JButton deleteBtn = new JButton("Delete Car");
        deleteBtn.addActionListener(e -> {
            if (selectedCar == null) { JOptionPane.showMessageDialog(this, "No car selected."); return; }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete \"" + selectedCar + "\" and all its trips and refuelings?",
                    "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            trips.deleteTripsByCarID(selectedCar.getID());
            refuelings.deleteRefuelingsByCarID(selectedCar.getID());
            cars.deleteCar(selectedCar);
            carsTable.clearSelection();
            onCarSelected.accept(null);
            sidePanel.refresh();
        });

        bottomPanel.add(unselectBtn);
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        add(bottomPanel);

        // add/edit form
        JPanel addPanel = new JPanel(new GridLayout(0, 6));
        addPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        addPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, FORM_HEIGHT));

        addPanel.add(new JLabel("Brand"));
        addPanel.add(new JLabel("Type"));
        addPanel.add(new JLabel("Year"));
        addPanel.add(new JLabel("License Plate"));
        addPanel.add(new JLabel("Starting KM"));
        addPanel.add(new JLabel());
        addPanel.add(brandField);
        addPanel.add(typeField);
        addPanel.add(yearField);
        addPanel.add(licensePlateField);
        addPanel.add(startingKMField);

        saveBtn.addActionListener(e -> {
            int yearVal = yearField.getText().isBlank() ? -1 : Integer.parseInt(yearField.getText());
            int kmVal   = startingKMField.getText().isBlank() ? -1 : Integer.parseInt(startingKMField.getText());

            String err;
            if (saveBtn.getText().equals("Save Changes") && selectedCar != null) {
                err = cars.updateCar(selectedCar, brandField.getText(), typeField.getText(),
                        yearVal, licensePlateField.getText(), kmVal);
                if (!err.isEmpty()) { JOptionPane.showMessageDialog(this, err); return; }
                saveBtn.setText("Add Car");
                carsTable.clearSelection();
                onCarSelected.accept(null);
            } else {
                err = cars.addCar(new Car(UUID.randomUUID().toString(),
                        brandField.getText(), typeField.getText(), yearVal,
                        licensePlateField.getText(), kmVal));
                if (!err.isEmpty()) { JOptionPane.showMessageDialog(this, err); return; }
            }
            brandField.setText(""); typeField.setText(""); yearField.setText("");
            licensePlateField.setText(""); startingKMField.setText("");
            sidePanel.refresh();
        });
        addPanel.add(saveBtn);
        add(addPanel);
    }
}
