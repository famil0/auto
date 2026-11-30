package hu.famil.auto;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

class CarsListPanel extends JPanel {

    public CarsListPanel(CarData cars) {
        setLayout(new BorderLayout());

        JTable carsTable = new JTable(cars);
        carsTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(carsTable);

        add(scrollPane);
    }
}
