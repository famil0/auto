package hu.famil.auto;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.UUID;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

class AddCarPanel extends JPanel {
    public AddCarPanel(CarData cars) {
        setLayout(new BorderLayout());

        JPanel gridPanel = new JPanel(new GridLayout(2, 5, 8, 0));

        JLabel brandLabel = new JLabel("Brand");
        JLabel typeLabel = new JLabel("Type");
        JLabel yearLabel = new JLabel("Year");
        JLabel licensePlateLabel = new JLabel("License Plate");
        JLabel startingKMLabel = new JLabel("Starting KM");

        JTextField brand = new JTextField();
        JTextField type = new JTextField();
        JTextField year = new JTextField();
        JTextField licensePlate = new JTextField();
        JTextField startingKM = new JTextField();

        DocumentFilter f = new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                if (string != null && string.matches("\\d*")) {
                    super.insertString(fb, offset, string, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text != null && text.matches("\\d*")) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        };

        ((AbstractDocument) year.getDocument()).setDocumentFilter(f);
        ((AbstractDocument) startingKM.getDocument()).setDocumentFilter(f);

        gridPanel.add(brandLabel);
        gridPanel.add(typeLabel);
        gridPanel.add(yearLabel);
        gridPanel.add(licensePlateLabel);
        gridPanel.add(startingKMLabel);

        gridPanel.add(brand);
        gridPanel.add(type);
        gridPanel.add(year);
        gridPanel.add(licensePlate);
        gridPanel.add(startingKM);

        add(gridPanel, BorderLayout.NORTH);

        JLabel error = new JLabel("", SwingConstants.CENTER);
        error.setForeground(Color.RED);

        JPanel bottomPanel = new JPanel();
        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> {
            String newUUID = UUID.randomUUID().toString();
            String errorMsg = cars.addCar(new Car(newUUID, brand.getText(), type.getText(),
                    Integer.parseInt(year.getText().equals("") ? "-1" : year.getText()), licensePlate.getText(), Integer.parseInt(startingKM.getText().equals("") ? "-1" : startingKM.getText())));
            error.setText(errorMsg);
            if (errorMsg.equals("")) {
                ScreenNavigator.showCarsListScreen();
            }
        });
        bottomPanel.add(addBtn);

        add(error, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
}
