package hu.famil.auto;

import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Side panel showing trip statistics for the currently selected car. */
class TripsSidePanel extends JPanel {

    private final TripData trips;
    private Car selectedCar;

    private final JLabel carLabel     = new JLabel();
    private final JLabel countLabel   = new JLabel();
    private final JLabel totalKmLabel = new JLabel();
    private final JLabel longestLabel = new JLabel();
    private final JLabel avgSpdLabel  = new JLabel();

    /**
     * Constructs the side panel and performs an initial data refresh.
     *
     * @param trips the trip data model to read statistics from
     */
    public TripsSidePanel(TripData trips) {
        this.trips = trips;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(210, 0));

        add(new JLabel("── Stats ──"));
        add(new JLabel(" "));
        add(carLabel);
        add(new JLabel(" "));
        add(countLabel);
        add(totalKmLabel);
        add(longestLabel);
        add(avgSpdLabel);

        refresh();
    }

    public void setSelectedCar(Car car) { this.selectedCar = car; refresh(); }

    /** Recomputes and updates all displayed statistics for the currently selected car. */
    public void refresh() {
        if (selectedCar == null) {
            carLabel.setText("No car selected");
            countLabel.setText("Trips: –");
            totalKmLabel.setText("Total km: –");
            longestLabel.setText("Longest: –");
            avgSpdLabel.setText("Avg speed: –");
            return;
        }
        carLabel.setText("<html><b>" + selectedCar.getBrand() + " " + selectedCar.getType() + "</b></html>");

        int count = 0, totalKm = 0, longest = 0;
        double totalHours = 0;
        for (int i = 0; i < trips.getRowCount(); i++) {
            Trip t = trips.getTripAt(i);
            if (!t.getCarID().equals(selectedCar.getID())) continue;
            int km = t.distanceKM();
            count++;
            totalKm += km;
            if (km > longest) longest = km;
            if (t.durationHours() != null) totalHours += t.durationHours();
        }
        countLabel.setText("Trips: " + count);
        totalKmLabel.setText("Total km: " + totalKm);
        longestLabel.setText("Longest: " + longest + " km");
        avgSpdLabel.setText(totalHours > 0
                ? String.format("Avg speed: %.1f km/h", totalKm / totalHours)
                : "Avg speed: –");
    }
}
