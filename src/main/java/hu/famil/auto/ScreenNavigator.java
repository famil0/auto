package hu.famil.auto;

import java.awt.CardLayout;

import javax.swing.JPanel;

/** Centralises navigation between named screens managed by a {@link CardLayout}. */
class ScreenNavigator {
    private static CardLayout layout;
    private static JPanel container;

    /**
     * Initialises the navigator with the application's card layout and its container panel.
     * Must be called once before any {@code show} call.
     *
     * @param cardLayout    the {@link CardLayout} controlling screen switching
     * @param cardContainer the panel that holds the card children
     */
    public static void init(CardLayout cardLayout, JPanel cardContainer) {
        layout = cardLayout;
        container = cardContainer;
    }

    /**
     * Displays the screen registered under the given name.
     *
     * @param name the card name as registered with the container
     */
    public static void show(String name) {
        layout.show(container, name);
    }

    /** Navigates to the cars list screen. */
    public static void showCarsListScreen() {
        layout.show(container, "carsListScreen");
    }

    /** Navigates to the trips screen. */
    public static void showTripScreen() {
        layout.show(container, "showTripScreen");
    }
}
