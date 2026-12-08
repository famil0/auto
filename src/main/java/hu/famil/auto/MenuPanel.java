package hu.famil.auto;

import java.awt.Component;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Vertical navigation menu panel displayed on the left side of the main window. */
class MenuPanel extends JPanel {

    /** Builds the menu with buttons for each major screen. */
    public MenuPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(200, 0));

        add(new JLabel("── Menu ──"));
        add(new JLabel(" "));

        add(createMenuButton("Cars",        () -> ScreenNavigator.show("carsListScreen")));
        add(createMenuButton("Trips",       () -> ScreenNavigator.show("showTripScreen")));
        add(createMenuButton("Refuelings",  () -> ScreenNavigator.show("showRefuelingScreen")));
        add(createMenuButton("Statistics",  () -> ScreenNavigator.show("statisticsScreen")));
    }

    /**
     * Creates a full-width menu button that invokes an action when clicked.
     *
     * @param text   the button label
     * @param action the action to run on click
     * @return the configured button
     */
    private static JButton createMenuButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, btn.getPreferredSize().height));
        btn.addActionListener(e -> action.run());
        return btn;
    }
}
