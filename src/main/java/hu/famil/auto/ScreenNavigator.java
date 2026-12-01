package hu.famil.auto;

import java.awt.CardLayout;

import javax.swing.JPanel;

class ScreenNavigator {
    private static CardLayout layout;
    private static JPanel container;

    public static void init(CardLayout cardLayout, JPanel cardContainer) {
        layout = cardLayout;
        container = cardContainer;
    }

    public static void show(String name) {
        layout.show(container, name);
    }

    public static void showCarsListScreen() {
        layout.show(container, "carsListScreen");
    }

    public static void showAddCarScreen() {
        layout.show(container, "addCarScreen");
    }

    public static void showTripScreen() {
        layout.show(container, "showTripScreen");
    }
}
