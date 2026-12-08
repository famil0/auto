package hu.famil.auto;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDateTime;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import javax.swing.text.AbstractDocument;

/** Panel for browsing, adding, editing, and deleting refueling records for the selected car. */
class RefuelingPanel extends JPanel {

    private static final int FORM_HEIGHT = 50;
    private Car selectedCar;
    private Refueling selectedRefueling;
    private final RefuelingSidePanel sidePanel;
    private final JLabel selectedCarLabel = new JLabel("No car selected.");
    private Runnable applyFilter;

    /**
     * Builds the refueling panel.
     *
     * @param refuelings the refueling data model
     * @param sidePanel  the side statistics panel to refresh after changes
     */
    public RefuelingPanel(RefuelingData refuelings, RefuelingSidePanel sidePanel) {
        this.sidePanel = sidePanel;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        selectedCarLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTable table = new JTable(refuelings);
        table.setFillsViewportHeight(true);

        TableRowSorter<RefuelingData> sorter = new TableRowSorter<>(refuelings);
        table.setRowSorter(sorter);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int viewRow = table.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = table.convertRowIndexToModel(viewRow);
                this.selectedRefueling = refuelings.getRefuelingAt(modelRow);
            } else {
                this.selectedRefueling = null;
            }
        });

        // date range pickers for the period filter
        DateTimePicker filterFrom = new DateTimePicker();
        DateTimePicker filterTo   = new DateTimePicker();
        // start unfiltered: widest possible range so every refueling is shown
        filterFrom.setLocalDateTime(LocalDateTime.of(1900, 1, 1, 0, 0));
        filterTo.setLocalDateTime(LocalDateTime.of(2100, 12, 31, 23, 59));

        applyFilter = () -> sorter.setRowFilter(new RowFilter<RefuelingData, Integer>() {
            @Override
            public boolean include(Entry<? extends RefuelingData, ? extends Integer> entry) {
                Refueling r = refuelings.getRefuelingAt(entry.getIdentifier());
                if (!r.getCarID().equals(selectedCar == null ? null : selectedCar.getID())) return false;
                LocalDateTime dt = r.getDateTime();
                if (dt == null) return true;
                return !dt.isBefore(filterFrom.getLocalDateTime())
                        && !dt.isAfter(filterTo.getLocalDateTime());
            }
        });
        applyFilter.run();

        JScrollPane scrollPane = new JScrollPane(table);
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
        DateTimePicker datePicker    = new DateTimePicker();
        JTextField odometerField     = new JTextField();
        JTextField litersField       = new JTextField();
        JTextField paidAmountField   = new JTextField();
        JCheckBox  fullTankBox       = new JCheckBox("Full tank");
        JTextField commentField      = new JTextField();
        JButton saveBtn = new JButton("Add Refueling");

        ((AbstractDocument) odometerField.getDocument()).setDocumentFilter(new NumericFilter());

        // bottom panel with Unselect / Edit / Delete buttons
        JPanel bottomPanel = new JPanel();
        bottomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton unselectBtn = new JButton("Unselect");
        unselectBtn.addActionListener(e -> {
            table.clearSelection();
            saveBtn.setText("Add Refueling");
        });

        JButton editBtn = new JButton("Edit Refueling");
        editBtn.addActionListener(e -> {
            if (selectedRefueling == null) { JOptionPane.showMessageDialog(this, "No refueling selected."); return; }
            datePicker.setLocalDateTime(selectedRefueling.getDateTime());
            odometerField.setText(String.valueOf(selectedRefueling.getOdometer()));
            litersField.setText(String.valueOf(selectedRefueling.getLiters()));
            paidAmountField.setText(String.valueOf(selectedRefueling.getPaidAmount()));
            fullTankBox.setSelected(selectedRefueling.isFullTank());
            commentField.setText(selectedRefueling.getComment());
            saveBtn.setText("Save Changes");
        });

        JButton deleteBtn = new JButton("Delete Refueling");
        deleteBtn.addActionListener(e -> {
            if (selectedRefueling == null) { JOptionPane.showMessageDialog(this, "No refueling selected."); return; }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this refueling?",
                    "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
            refuelings.deleteRefueling(selectedRefueling);
            table.clearSelection();
            selectedRefueling = null;
            sidePanel.refresh();
        });

        bottomPanel.add(unselectBtn);
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        add(bottomPanel);

        // form row 1: date label + picker spanning full width
        JPanel dateRow = new JPanel(new GridLayout(0, 2));
        dateRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, FORM_HEIGHT));
        dateRow.add(new JLabel("Date"));
        dateRow.add(new JLabel());
        dateRow.add(datePicker);
        dateRow.add(new JLabel());
        add(dateRow);

        // form row 2: odometer, liters, paid, full-tank checkbox, comment
        JPanel addPanel = new JPanel(new GridLayout(0, 5));
        addPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        addPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, FORM_HEIGHT));
        addPanel.add(new JLabel("Odometer (km)"));
        addPanel.add(new JLabel("Liters"));
        addPanel.add(new JLabel("Paid (Ft)"));
        addPanel.add(new JLabel("Full tank"));
        addPanel.add(new JLabel("Comment"));
        addPanel.add(odometerField);
        addPanel.add(litersField);
        addPanel.add(paidAmountField);
        addPanel.add(fullTankBox);
        addPanel.add(commentField);
        add(addPanel);

        JPanel saveBtnPanel = new JPanel();
        saveBtnPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtnPanel.add(saveBtn);
        add(saveBtnPanel);

        saveBtn.addActionListener(e -> {
            if (selectedCar == null) { JOptionPane.showMessageDialog(this, "No car selected."); return; }

            double litersVal, paidVal;
            int odometerVal;
            try {
                litersVal   = Double.parseDouble(litersField.getText());
                paidVal     = Double.parseDouble(paidAmountField.getText());
                odometerVal = odometerField.getText().isBlank() ? -1 : Integer.parseInt(odometerField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Liters and Paid must be valid numbers.");
                return;
            }

            // back-calculate price per litre for the table column
            double pricePerLiter = litersVal > 0 ? paidVal / litersVal : 0;

            String err;
            if (saveBtn.getText().equals("Save Changes") && selectedRefueling != null) {
                err = refuelings.updateRefueling(selectedRefueling,
                        datePicker.getLocalDateTime(), odometerVal,
                        litersVal, pricePerLiter, paidVal, fullTankBox.isSelected(), commentField.getText());
                if (!err.isEmpty()) { JOptionPane.showMessageDialog(this, err); return; }
                saveBtn.setText("Add Refueling");
                table.clearSelection();
                selectedRefueling = null;
            } else {
                err = refuelings.addRefueling(new Refueling(selectedCar.getID(),
                        datePicker.getLocalDateTime(), odometerVal,
                        litersVal, pricePerLiter, paidVal, fullTankBox.isSelected(), commentField.getText()));
                if (!err.isEmpty()) { JOptionPane.showMessageDialog(this, err); return; }
            }
            odometerField.setText(""); litersField.setText("");
            paidAmountField.setText(""); fullTankBox.setSelected(false); commentField.setText("");
            sidePanel.refresh();
        });
    }

    /**
     * Switches the active car filter, updating the label and re-applying the table row filter.
     *
     * @param car the newly selected car, or {@code null} to clear the selection
     */
    public void setSelectedCar(Car car) {
        this.selectedCar = car;
        selectedCarLabel.setText(car == null ? "No car selected." : "Selected: " + car);
        applyFilter.run();
    }
}
