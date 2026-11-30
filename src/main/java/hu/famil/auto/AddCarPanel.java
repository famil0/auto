package hu.famil.auto;

import java.awt.BorderLayout;

import javax.swing.JPanel;
import javax.swing.JTextArea;

class AddCarPanel extends JPanel {
    public AddCarPanel() {
        setLayout(new BorderLayout());

        JTextArea brand = new JTextArea("asdasdsa");

        add(brand);
    }
    
}
