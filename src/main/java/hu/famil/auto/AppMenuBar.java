package hu.famil.auto;

import java.awt.event.KeyEvent;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;

/**
 * The application's main menu bar. Provides a "View" menu for switching between
 * the screens (cars, trips, refuelings, statistics) and a "Program" menu with an exit item.
 */
class AppMenuBar extends JMenuBar {

    /**
     * Builds the menu bar and wires each item to the matching screen navigation.
     *
     * @param frame the main application window (used by the Exit item)
     */
    public AppMenuBar(JFrame frame) {
        // --- View menu: screen navigation ---
        JMenu viewMenu = new JMenu("View");
        viewMenu.setMnemonic(KeyEvent.VK_V);

        viewMenu.add(createItem("Cars",       KeyEvent.VK_C, "carsListScreen"));
        viewMenu.add(createItem("Trips",      KeyEvent.VK_T, "showTripScreen"));
        viewMenu.add(createItem("Refuelings", KeyEvent.VK_R, "showRefuelingScreen"));
        viewMenu.add(createItem("Statistics", KeyEvent.VK_S, "statisticsScreen"));

        // --- Program menu: exit ---
        JMenu programMenu = new JMenu("Program");
        programMenu.setMnemonic(KeyEvent.VK_P);

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setMnemonic(KeyEvent.VK_X);
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));
        // triggers the window-closing path so the shutdown hook can save the data
        exitItem.addActionListener(e -> frame.dispose());
        programMenu.add(exitItem);

        add(viewMenu);
        add(programMenu);
    }

    /**
     * Creates a menu item that navigates to the given screen when selected.
     *
     * @param text       the item label
     * @param mnemonic   the keyboard mnemonic (Alt + letter)
     * @param screenName the card name to show via {@link ScreenNavigator}
     * @return the configured menu item
     */
    private static JMenuItem createItem(String text, int mnemonic, String screenName) {
        JMenuItem item = new JMenuItem(text);
        item.setMnemonic(mnemonic);
        item.addActionListener(e -> ScreenNavigator.show(screenName));
        return item;
    }
}
