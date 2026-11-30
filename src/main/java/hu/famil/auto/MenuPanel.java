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
    public MenuPanel(CardLayout mainCardLayout, JPanel mainPanel) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(200, 0));

        JLabel menuLabel = new JLabel("Menu");
        add(menuLabel);

        JButton showCarsListBtn = createMenuButton("Show Cars");
        showCarsListBtn.addActionListener(e -> mainCardLayout.show(mainPanel, "carsListScreen"));

        JButton showAddCarBtn = createMenuButton("Add Car");
        showAddCarBtn.addActionListener(e -> mainCardLayout.show(mainPanel, "addCarScreen"));

        add(showCarsListBtn);
        add(showAddCarBtn);
    }

    private static JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        return button;
    }
}
