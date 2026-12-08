package hu.famil.auto;

import javax.swing.text.*;

/** A {@link DocumentFilter} that restricts text-field input to digit characters only. */
public class NumericFilter extends DocumentFilter {

    /**
     * Allows the insertion only if {@code text} consists entirely of digits.
     *
     * @param fb     the filter bypass
     * @param offset the insertion position
     * @param text   the text to insert
     * @param attr   character attributes
     * @throws BadLocationException if the offset is invalid
     */
    @Override
    public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
            throws BadLocationException {
        if (text != null && text.matches("\\d*")) {
            super.insertString(fb, offset, text, attr);
        }
    }

    /**
     * Allows the replacement only if {@code text} consists entirely of digits.
     *
     * @param fb     the filter bypass
     * @param offset the start of the region to replace
     * @param length the length of the region to replace
     * @param text   the replacement text
     * @param attrs  character attributes
     * @throws BadLocationException if the offset or length is invalid
     */
    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        if (text != null && text.matches("\\d*")) {
            super.replace(fb, offset, length, text, attrs);
        }
    }
}
