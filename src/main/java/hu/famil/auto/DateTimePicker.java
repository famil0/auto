package hu.famil.auto;

import java.awt.FlowLayout;
import java.time.LocalDateTime;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 * A compact date/time picker composed of five side-by-side spinners:
 * year, month, day, hour, and minute. Each spinner can be scrolled or
 * adjusted with the arrow keys independently.
 */
class DateTimePicker extends JPanel {

    private final JSpinner yearSpinner  = new JSpinner(new SpinnerNumberModel(2024, 1900, 2100, 1));
    private final JSpinner monthSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
    private final JSpinner daySpinner   = new JSpinner(new SpinnerNumberModel(1, 1, 31, 1));
    private final JSpinner hourSpinner  = new JSpinner(new SpinnerNumberModel(0, 0, 23, 1));
    private final JSpinner minSpinner   = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));

    /** Creates the picker and initialises all spinners to the current date and time. */
    public DateTimePicker() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 2, 0));
        setOpaque(false);

        fixWidth(yearSpinner,  55);
        fixWidth(monthSpinner, 35);
        fixWidth(daySpinner,   35);
        fixWidth(hourSpinner,  35);
        fixWidth(minSpinner,   35);

        add(yearSpinner);
        add(new JLabel("-"));
        add(monthSpinner);
        add(new JLabel("-"));
        add(daySpinner);
        add(new JLabel(" "));
        add(hourSpinner);
        add(new JLabel(":"));
        add(minSpinner);

        // default value: now
        setLocalDateTime(LocalDateTime.now());

        // set minimum size so the component does not overflow in a GridLayout cell
        int minW = 55 + 35 + 35 + 35 + 35 + 30; // spinners + separators approx.
        java.awt.Dimension pref = new java.awt.Dimension(minW, yearSpinner.getPreferredSize().height + 4);
        setMinimumSize(pref);
        setPreferredSize(pref);
        setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, pref.height));
    }

    /**
     * Constrains a spinner to a fixed pixel width and suppresses the default
     * text-editor label to prevent it from widening the cell.
     *
     * @param s     the spinner to constrain
     * @param width the desired width in pixels
     */
    private static void fixWidth(JSpinner s, int width) {
        s.setPreferredSize(new java.awt.Dimension(width, s.getPreferredSize().height));
        // suppress the editor text so it doesn't widen the spinner
        ((JSpinner.DefaultEditor) s.getEditor()).getTextField().setColumns(0);
    }

    /**
     * Returns the date/time currently shown by the spinners as a {@link LocalDateTime}.
     * The day value is clamped to the last valid day of the selected month
     * (e.g. 30 February becomes 28 or 29 February).
     *
     * @return the selected date/time
     */
    public LocalDateTime getLocalDateTime() {
        int year  = (int) yearSpinner.getValue();
        int month = (int) monthSpinner.getValue();
        int day   = (int) daySpinner.getValue();
        int hour  = (int) hourSpinner.getValue();
        int min   = (int) minSpinner.getValue();

        // clamp day: e.g. February 30 → February 28/29
        int maxDay = java.time.YearMonth.of(year, month).lengthOfMonth();
        if (day > maxDay) day = maxDay;

        return LocalDateTime.of(year, month, day, hour, min);
    }

    /**
     * Sets all spinners to reflect the given {@link LocalDateTime}.
     * Does nothing if {@code ldt} is {@code null}.
     *
     * @param ldt the date/time to display, or {@code null} to leave unchanged
     */
    public void setLocalDateTime(LocalDateTime ldt) {
        if (ldt == null) return;
        yearSpinner.setValue(ldt.getYear());
        monthSpinner.setValue(ldt.getMonthValue());
        daySpinner.setValue(ldt.getDayOfMonth());
        hourSpinner.setValue(ldt.getHour());
        minSpinner.setValue(ldt.getMinute());
    }
}
