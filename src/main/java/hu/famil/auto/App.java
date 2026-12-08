package hu.famil.auto;

import java.awt.BorderLayout;
import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Application entry point: initialises data, builds the Swing UI, and registers a shutdown hook for persistence. */
public class App {
    private static final CarData cars = new CarData();
    private static final TripData trips = new TripData();
    private static final RefuelingData refuelings = new RefuelingData();

    /** Launches the application on the Event Dispatch Thread. */
    public static void main(String[] args) {

        // Late binding for current odometer calculation
        cars.setDependencies(trips, refuelings);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                cars.saveCars(AppPaths.CARS_FILE);
                trips.saveTrips(AppPaths.TRIPS_FILE);
                refuelings.saveRefuelings(AppPaths.REFUELINGS_FILE);
            } catch (Exception e) {
                System.err.println("Failed to save data: " + e.getMessage());
            }
        }));

        SwingUtilities.invokeLater(() -> {
            JFrame.setDefaultLookAndFeelDecorated(true);
            JFrame frame = new JFrame("Cars Database");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 650);
            frame.setResizable(false);

            CardLayout cardLayout = new CardLayout();
            JPanel mainPanel = new JPanel(cardLayout);
            ScreenNavigator.init(cardLayout, mainPanel);

            // side panels
            CarsSidePanel     carsSidePanel      = new CarsSidePanel(cars);
            TripsSidePanel    tripsSidePanel     = new TripsSidePanel(trips);
            RefuelingSidePanel refuelingSidePanel = new RefuelingSidePanel(refuelings);

            // statistics panel (no dedicated side panel)
            StatisticsPanel statisticsPanel = new StatisticsPanel(cars, trips, refuelings);

            // content panels
            TripPanel      tripPanel      = new TripPanel(trips, tripsSidePanel);
            RefuelingPanel refuelingPanel = new RefuelingPanel(refuelings, refuelingSidePanel);
            CarsListPanel  carsListPanel  = new CarsListPanel(cars, trips, refuelings, carsSidePanel, selectedCar -> {
                tripPanel.setSelectedCar(selectedCar);
                refuelingPanel.setSelectedCar(selectedCar);
                tripsSidePanel.setSelectedCar(selectedCar);
                refuelingSidePanel.setSelectedCar(selectedCar);
                statisticsPanel.refreshCarCombo();
            });

            // wrappers: content panel + side panel
            mainPanel.add(wrap(carsListPanel,  carsSidePanel),      "carsListScreen");
            mainPanel.add(wrap(tripPanel,       tripsSidePanel),     "showTripScreen");
            mainPanel.add(wrap(refuelingPanel,  refuelingSidePanel), "showRefuelingScreen");
            mainPanel.add(statisticsPanel,                           "statisticsScreen");

            frame.add(new MenuPanel(), BorderLayout.WEST);
            frame.add(mainPanel);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /**
     * Wraps a content panel and a side panel in a {@link BorderLayout} container,
     * placing the content in the center and the side panel on the east.
     *
     * @param content the main content panel
     * @param side    the side statistics panel
     * @return a wrapper panel combining both
     */
    private static JPanel wrap(JPanel content, JPanel side) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(content, BorderLayout.CENTER);
        wrapper.add(side, BorderLayout.EAST);
        return wrapper;
    }
}
