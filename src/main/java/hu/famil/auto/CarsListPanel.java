package hu.famil.auto;

import java.awt.BorderLayout;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

class CarsListPanel extends JPanel {

    private Car selectedCar;

    public CarsListPanel(CarData cars, TripData trips, Consumer<Car> selectedCar) {
        setLayout(new BorderLayout());

        JTable carsTable = new JTable(cars);
        carsTable.setFillsViewportHeight(true);

        carsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int viewRow = carsTable.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = carsTable.convertRowIndexToModel(viewRow);
                this.selectedCar = cars.getCarAt(modelRow);
                selectedCar.accept(this.selectedCar);
            } else {
                this.selectedCar = null;
            }
        });

        JScrollPane scrollPane = new JScrollPane(carsTable);

        JPanel bottomPanel = new JPanel();
        JButton deleteBtn = new JButton("Delete Car");

        deleteBtn.addActionListener(e -> {
            trips.deleteTripsByCarID(this.selectedCar.getID());
            cars.deleteCar(this.selectedCar);
            selectedCar.accept(null);
        });

        bottomPanel.add(deleteBtn);

        add(scrollPane);
        add(bottomPanel, BorderLayout.SOUTH);
    }
}
