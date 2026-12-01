package hu.famil.auto;

import java.awt.BorderLayout;
import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class App {
    private static CarData cars = new CarData();

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            JFrame.setDefaultLookAndFeelDecorated(true);
            JFrame frame = new JFrame("Cars databse");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 600);
            frame.setResizable(false);

            CardLayout cardLayout = new CardLayout();
            JPanel mainPanel = new JPanel(cardLayout);
            ScreenNavigator.init(cardLayout, mainPanel);

            CarsListPanel carsListPanel = new CarsListPanel(cars, selectedCar -> {
                System.out.println(selectedCar);
            });
            mainPanel.add(carsListPanel, "carsListScreen");

            mainPanel.add(new AddCarPanel(cars), "addCarScreen");

            frame.add(new MenuPanel(), BorderLayout.WEST);
            frame.add(mainPanel);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
