package hu.famil.auto;

import hu.famil.auto.Car;

import java.util.List;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

public class App {
    private static CarData cars = new CarData();
    private static JPanel menuPanel;
    private static JPanel mainPanel;

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            JFrame.setDefaultLookAndFeelDecorated(true);
            JFrame frame = new JFrame("Cars databse");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 600);
            frame.setResizable(false);

            createMainPanel();
            createMenuPanel();

            frame.add(menuPanel, BorderLayout.WEST);
            frame.add(mainPanel, BorderLayout.CENTER);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static void createMainPanel() {
        mainPanel = new JPanel(new BorderLayout());

        JTable carsTable = new JTable(cars);
        carsTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(carsTable);
        mainPanel.add(scrollPane);
    }

    private static void createMenuPanel() {
        menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        menuPanel.setPreferredSize(new Dimension(200, 0));

        JLabel menuLabel = new JLabel("Menu");
        menuPanel.add(menuLabel);
    }
}
