package hu.famil.auto;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

public class CarData extends AbstractTableModel {
    private List<Car> cars = new ArrayList<>();
    private final String[] columnNames = { "Brand", "Type", "Year", "License Plate", "Starting KM" };

    public CarData() {
        this.cars.add(new Car("Opel", "Zafira", 2017, "ABC-123", 10000));
        this.cars.add(new Car("Suzuki", "Swift", 2024, "AABB-037", 0));

    }

    public void addCar(Car car) {
        cars.add(car);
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
