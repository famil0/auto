package hu.famil.auto;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.JSpinner.DateEditor;

/**
 * A {@link JSpinner} wrapper that works with {@link LocalDateTime} instead of {@link java.util.Date}.
 * Uses the format {@code yyyy-MM-dd HH:mm} in its editor.
 */
class DateSpinner extends JSpinner {

    private static final String FORMAT = "yyyy-MM-dd HH:mm";

    /** Creates a date/time spinner with the default format. */
    public DateSpinner() {
        super(new SpinnerDateModel());
        setEditor(new DateEditor(this, FORMAT));
    }

    /** Returns the spinner's current value as a {@link LocalDateTime}. */
    public LocalDateTime getLocalDateTime() {
        Date d = (Date) getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * Sets the spinner's value from a {@link LocalDateTime}.
     * Does nothing if {@code ldt} is {@code null}.
     *
     * @param ldt the date/time to display, or {@code null} to leave the current value unchanged
     */
    public void setLocalDateTime(LocalDateTime ldt) {
        if (ldt == null) return;
        setValue(Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant()));
    }
}
