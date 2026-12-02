package hu.famil.auto;

import java.awt.GridLayout;
import java.util.UUID;
import java.util.function.Consumer;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;

class CarsListPanel extends JPanel {

    private Car selectedCar;

    public CarsListPanel(CarData cars, TripData trips, Consumer<Car> selectedCar) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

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

        JButton unselectBtn = new JButton("Unselect Car");
        unselectBtn.addActionListener(e -> {
            selectedCar.accept(null);
            carsTable.clearSelection();
        });

        bottomPanel.add(unselectBtn);
        bottomPanel.add(deleteBtn);

        add(scrollPane);
        add(bottomPanel);

        JPanel addPanel = new JPanel(new GridLayout(0, 6));
        JLabel brandLabel = new JLabel("Brand");
        JLabel typeLabel = new JLabel("Type");
        JLabel yearLabel = new JLabel("Year");
        JLabel licensePlateLabel = new JLabel("License Plate");
        JLabel startingKMLabel = new JLabel("Starting KM");
        addPanel.add(brandLabel);
        addPanel.add(typeLabel);
        addPanel.add(yearLabel);
        addPanel.add(licensePlateLabel);
        addPanel.add(startingKMLabel);
        addPanel.add(new JLabel());

        JTextField brand = new JTextField();
        JTextField type = new JTextField();
        JTextField year = new JTextField();
        ((AbstractDocument) year.getDocument()).setDocumentFilter(new NumericFilter());
        JTextField licensePlate = new JTextField();
        JTextField startingKM = new JTextField();
        ((AbstractDocument) startingKM.getDocument()).setDocumentFilter(new NumericFilter());
        addPanel.add(brand);
        addPanel.add(type);
        addPanel.add(year);
        addPanel.add(licensePlate);
        addPanel.add(startingKM);

        JButton addBtn = new JButton("Add Car");
        addBtn.addActionListener(e -> {
            String uuid = UUID.randomUUID().toString();
            cars.addCar(new Car(uuid, brand.getText(), type.getText(),
                    Integer.parseInt(year.getText().equals("") ? "-1" : year.getText()),
                    licensePlate.getText(),
                    Integer.parseInt(startingKM.getText().equals("") ? "-1" : startingKM.getText())));
        });
        addPanel.add(addBtn);

        add(addPanel);
    }
}
