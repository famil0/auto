package hu.famil.auto;

import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

class MenuPanel extends JPanel {
    public MenuPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(200, 0));

        JLabel menuLabel = new JLabel("Menu");
        add(menuLabel);

        JButton showCarsListBtn = createMenuButton("Show Cars");
        showCarsListBtn.addActionListener(e -> ScreenNavigator.showCarsListScreen());

        JButton showAddCarBtn = createMenuButton("New Car");
        showAddCarBtn.addActionListener(e -> ScreenNavigator.showAddCarScreen());

        JButton showTripBtn = createMenuButton("Show Trips");
        showTripBtn.addActionListener(e -> ScreenNavigator.showTripScreen());

        add(showCarsListBtn);
        add(showAddCarBtn);
        add(showTripBtn);
    }

    private static JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        return button;
    }
}
