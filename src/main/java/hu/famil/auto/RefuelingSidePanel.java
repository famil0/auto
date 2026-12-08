package hu.famil.auto;

import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Side panel showing refueling statistics for the currently selected car. */
class RefuelingSidePanel extends JPanel {

    private final RefuelingData refuelings;
    private Car selectedCar;

    private final JLabel carLabel        = new JLabel();
    private final JLabel countLabel      = new JLabel();
    private final JLabel totalLitersLbl  = new JLabel();
    private final JLabel totalCostLbl    = new JLabel();
    private final JLabel avgPriceLbl     = new JLabel();
    private final JLabel avgConsLbl      = new JLabel();

    /**
     * Constructs the side panel and performs an initial data refresh.
     *
     * @param refuelings the refueling data model to read statistics from
     */
    public RefuelingSidePanel(RefuelingData refuelings) {
        this.refuelings = refuelings;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(210, 0));

        add(new JLabel("── Stats ──"));
        add(new JLabel(" "));
        add(carLabel);
        add(new JLabel(" "));
        add(countLabel);
        add(totalLitersLbl);
        add(totalCostLbl);
        add(avgPriceLbl);
        add(avgConsLbl);

        refresh();
    }

    public void setSelectedCar(Car car) { this.selectedCar = car; refresh(); }

    /** Recomputes and updates all displayed statistics for the currently selected car. */
    public void refresh() {
        if (selectedCar == null) {
            carLabel.setText("No car selected");
            countLabel.setText("Refuelings: –");
            totalLitersLbl.setText("Total liters: –");
            totalCostLbl.setText("Total cost: –");
            avgPriceLbl.setText("Avg price/L: –");
            avgConsLbl.setText("Cons.: –");
            return;
        }
        carLabel.setText("<html><b>" + selectedCar.getBrand() + " " + selectedCar.getType() + "</b></html>");

        int count = 0;
        double totalLiters = 0, totalCost = 0;
        for (int i = 0; i < refuelings.getRowCount(); i++) {
            Refueling r = refuelings.getRefuelingAt(i);
            if (!r.getCarID().equals(selectedCar.getID())) continue;
            count++;
            totalLiters += r.getLiters();
            totalCost   += r.getPaidAmount();
        }
        countLabel.setText("Refuelings: " + count);
        totalLitersLbl.setText(String.format("Total liters: %.1f", totalLiters));
        totalCostLbl.setText(String.format("Total cost: %.0f Ft", totalCost));
        avgPriceLbl.setText(count == 0 ? "Avg price/L: –"
                : String.format("Avg price/L: %.1f", totalCost / totalLiters));

        Double cons = refuelings.avgConsumption(selectedCar.getID());
        avgConsLbl.setText(cons == null ? "Cons.: –"
                : String.format("Cons.: %.2f L/100km", cons));
    }
}
