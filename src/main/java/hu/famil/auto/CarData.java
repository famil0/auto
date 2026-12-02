package hu.famil.auto;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

public class CarData extends AbstractTableModel {
    private List<Car> cars = new ArrayList<>();
    private final String[] columnNames = { "Brand", "Type", "Year", "License Plate", "Starting KM" };

    public CarData() {
        this.cars.add(new Car("123abc", "Opel", "Zafira", 2017, "ABC-123", 10000));
        this.cars.add(new Car("456def", "Suzuki", "Swift", 2024, "AABB-037", 0));
    }

    // adds a new car to the list if the license plate has not been in the list already 
    // returns an error message, or an empty String if adding was successful
    public String addCar(Car newCar) {
        if (newCar.getBrand().equals("") || newCar.getType().equals("") || newCar.getYear() == -1
                || newCar.getStartingKM() == -1) {
            return "Some of the fields are empty!";
        }
        for (Car car : cars) {
            if (newCar.getLicensePlate().equals(car.getLicensePlate())) {
                return "This license plate is already in the database!";
            }
        }
        cars.add(newCar);
        fireTableDataChanged();
        return "";
    }

    public void deleteCar(Car car) {
        cars.remove(car);
        fireTableRowsDeleted(0, cars.size());
    }

    public Car getCarAt(int index) {
        return cars.get(index);
    }

    @Override
    public int getRowCount() {
        return this.cars.size();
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
                return Integer.class;
            case 4:
                return Integer.class;
            default:
                return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Car car = cars.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return car.getBrand();
            case 1:
                return car.getType();
            case 2:
                return car.getYear();
            case 3:
                return car.getLicensePlate();
            default:
                return car.getStartingKM();
        }
    }
}
