package hu.famil.auto;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Panel that computes and displays aggregate statistics for a car over a user-specified date range. */
class StatisticsPanel extends JPanel {

    private static final int FORM_HEIGHT = 50;

    private final CarData cars;
    private final TripData trips;
    private final RefuelingData refuelings;

    private final JComboBox<Car> carCombo      = new JComboBox<>();
    private final JLabel totalDistanceLabel    = new JLabel("–");
    private final JLabel avgSpeedLabel         = new JLabel("–");
    private final JLabel avgConsLabel          = new JLabel("–");
    private final JLabel totalLitersLabel      = new JLabel("–");
    private final JLabel totalCostLabel        = new JLabel("–");

    /**
     * Builds the statistics panel.
     *
     * @param cars       the car data model
     * @param trips      the trip data model
     * @param refuelings the refueling data model
     */
    public StatisticsPanel(CarData cars, TripData trips, RefuelingData refuelings) {
        this.cars = cars;
        this.trips = trips;
        this.refuelings = refuelings;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        refreshCarCombo();

        // filter form: car selector + date range pickers
        JPanel filterPanel = new JPanel(new GridLayout(0, 4));
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, FORM_HEIGHT));

        filterPanel.add(new JLabel("Car"));
        filterPanel.add(new JLabel("From"));
        filterPanel.add(new JLabel("To"));
        filterPanel.add(new JLabel());

        DateTimePicker fromSpinner = new DateTimePicker();
        DateTimePicker toSpinner   = new DateTimePicker();
        // start with the widest possible range so the first calculation covers all data
        fromSpinner.setLocalDateTime(java.time.LocalDateTime.of(1900, 1, 1, 0, 0));
        toSpinner.setLocalDateTime(java.time.LocalDateTime.of(2100, 12, 31, 23, 59));
        JButton calcBtn = new JButton("Calculate");

        filterPanel.add(carCombo);
        filterPanel.add(fromSpinner);
        filterPanel.add(toSpinner);
        filterPanel.add(calcBtn);
        add(filterPanel);

        // results panel
        JPanel resultPanel = new JPanel(new GridLayout(0, 2));
        resultPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        resultPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 5 * FORM_HEIGHT / 2));
        resultPanel.add(new JLabel("Total distance:"));  resultPanel.add(totalDistanceLabel);
        resultPanel.add(new JLabel("Avg speed:"));       resultPanel.add(avgSpeedLabel);
        resultPanel.add(new JLabel("Avg consumption:")); resultPanel.add(avgConsLabel);
        resultPanel.add(new JLabel("Total liters:"));    resultPanel.add(totalLitersLabel);
        resultPanel.add(new JLabel("Total fuel cost:")); resultPanel.add(totalCostLabel);
        add(resultPanel);

        calcBtn.addActionListener(e -> {
            Car selectedCar = (Car) carCombo.getSelectedItem();
            if (selectedCar == null) { JOptionPane.showMessageDialog(this, "No car selected."); return; }

            LocalDateTime from = fromSpinner.getLocalDateTime();
            LocalDateTime to   = toSpinner.getLocalDateTime();
            if (!to.isAfter(from)) {
                JOptionPane.showMessageDialog(this, "\"To\" must be after \"From\".");
                return;
            }
            calculate(selectedCar, from, to);
        });
    }

    /**
     * Computes trip and refueling statistics for {@code car} within the given date range
     * and updates the result labels.
     *
     * @param car  the car to analyse
     * @param from start of the date range (inclusive)
     * @param to   end of the date range (inclusive)
     */
    private void calculate(Car car, LocalDateTime from, LocalDateTime to) {
        List<Trip> periodTrips = trips.getTripsForCar(car.getID()).stream()
                .filter(t -> t.getStartDateTime() != null
                        && !t.getStartDateTime().isBefore(from)
                        && !t.getStartDateTime().isAfter(to))
                .collect(Collectors.toList());

        if (periodTrips.isEmpty()) {
            setAllLabels("Not enough data");
            JOptionPane.showMessageDialog(this, "Not enough data: no trips in the selected period.");
            return;
        }

        int totalKM = periodTrips.stream().mapToInt(Trip::distanceKM).sum();
        totalDistanceLabel.setText(totalKM + " km");

        double totalHours = periodTrips.stream()
                .mapToDouble(t -> t.durationHours() != null ? t.durationHours() : 0).sum();
        avgSpeedLabel.setText(totalHours > 0
                ? String.format("%.1f km/h", totalKM / totalHours)
                : "Not enough data");

        List<Refueling> periodRef = refuelings.getRefuelingsForCar(car.getID()).stream()
                .filter(r -> r.getDateTime() != null
                        && !r.getDateTime().isBefore(from)
                        && !r.getDateTime().isAfter(to))
                .collect(Collectors.toList());

        if (periodRef.isEmpty()) {
            avgConsLabel.setText("Not enough data");
            totalLitersLabel.setText("Not enough data");
            totalCostLabel.setText("Not enough data");
        } else {
            double totalLiters = periodRef.stream().mapToDouble(Refueling::getLiters).sum();
            double totalCost   = periodRef.stream().mapToDouble(Refueling::getPaidAmount).sum();
            totalLitersLabel.setText(String.format("%.2f L", totalLiters));
            totalCostLabel.setText(String.format("%.0f Ft", totalCost));

            List<Refueling> fullTanks = periodRef.stream()
                    .filter(Refueling::isFullTank).collect(Collectors.toList());
            if (fullTanks.size() >= 2) {
                double litForCalc = fullTanks.stream().skip(1).mapToDouble(Refueling::getLiters).sum();
                int kmForCalc = fullTanks.get(fullTanks.size() - 1).getOdometer()
                        - fullTanks.get(0).getOdometer();
                avgConsLabel.setText(kmForCalc > 0
                        ? String.format("%.2f L/100km", litForCalc / kmForCalc * 100)
                        : "Not enough data");
            } else {
                avgConsLabel.setText("Not enough data (need 2+ full-tank entries)");
            }
        }
    }

    /**
     * Sets the same placeholder text on all result labels at once.
     *
     * @param text the text to display in every result label
     */
    private void setAllLabels(String text) {
        totalDistanceLabel.setText(text);
        avgSpeedLabel.setText(text);
        avgConsLabel.setText(text);
        totalLitersLabel.setText(text);
        totalCostLabel.setText(text);
    }

    /**
     * Repopulates the car combo box from the current car list,
     * restoring the previously selected car if it still exists.
     */
    public void refreshCarCombo() {
        Car selected = (Car) carCombo.getSelectedItem();
        carCombo.removeAllItems();
        for (Car c : cars.getAllCars()) carCombo.addItem(c);
        if (selected != null) carCombo.setSelectedItem(selected);
    }
}
