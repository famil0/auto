package hu.famil.auto;

import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Side panel showing aggregate statistics for the car fleet (count, oldest/newest year). */
class CarsSidePanel extends JPanel {

    private final CarData cars;
    private final JLabel countLabel   = new JLabel();
    private final JLabel oldestLabel  = new JLabel();
    private final JLabel newestLabel  = new JLabel();

    /**
     * Constructs the side panel and performs an initial data refresh.
     *
     * @param cars the car data model to read statistics from
     */
    public CarsSidePanel(CarData cars) {
        this.cars = cars;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(210, 0));

        add(new JLabel("── Stats ──"));
        add(new JLabel(" "));
        add(countLabel);
        add(oldestLabel);
        add(newestLabel);

        refresh();
    }

    /** Recomputes and updates all displayed statistics from the current car data. */
    public void refresh() {
        int count = cars.getRowCount();
        countLabel.setText("Cars: " + count);
        if (count == 0) {
            oldestLabel.setText("Oldest year: –");
            newestLabel.setText("Newest year: –");
            return;
        }
        int oldest = Integer.MAX_VALUE, newest = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            int y = cars.getCarAt(i).getYear();
            if (y < oldest) oldest = y;
            if (y > newest) newest = y;
        }
        oldestLabel.setText("Oldest year: " + oldest);
        newestLabel.setText("Newest year: " + newest);
    }
}
