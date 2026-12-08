package hu.famil.auto;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;

/**
 * Tests for DateTimeUtil.
 * Covers: format, parse, validate.
 */
public class DateTimeUtilTest {

    // --- format ---

    @Test
    public void testFormat_normalDateTime() {
        LocalDateTime dt = LocalDateTime.of(2024, 3, 15, 8, 30);
        assertEquals("2024-03-15 08:30", DateTimeUtil.format(dt));
    }

    @Test
    public void testFormat_null_returnsEmptyString() {
        assertEquals("", DateTimeUtil.format(null));
    }

    // --- parse ---

    @Test
    public void testParse_validString() {
        LocalDateTime dt = DateTimeUtil.parse("2024-06-20 14:45");
        assertNotNull(dt);
        assertEquals(2024, dt.getYear());
        assertEquals(6,    dt.getMonthValue());
        assertEquals(20,   dt.getDayOfMonth());
        assertEquals(14,   dt.getHour());
        assertEquals(45,   dt.getMinute());
    }

    @Test
    public void testParse_nullInput_returnsNull() {
        assertNull(DateTimeUtil.parse(null));
    }

    @Test
    public void testParse_blankInput_returnsNull() {
        assertNull(DateTimeUtil.parse("   "));
    }

    @Test
    public void testParse_wrongFormat_returnsNull() {
        assertNull(DateTimeUtil.parse("20/06/2024 14:45"));
    }

    // --- validate ---

    @Test
    public void testValidate_validString_returnsEmpty() {
        assertEquals("", DateTimeUtil.validate("2024-01-01 00:00", "Field"));
    }

    @Test
    public void testValidate_blankString_returnsError() {
        assertFalse(DateTimeUtil.validate("", "Field").isEmpty());
    }

    @Test
    public void testValidate_wrongFormat_returnsError() {
        assertFalse(DateTimeUtil.validate("01-01-2024 00:00", "Field").isEmpty());
    }
}
