package hu.famil.auto;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;

/**
 * Tests for RefuelingData.
 * Covers: addRefueling (success + validation), updateRefueling,
 *         deleteRefueling, deleteRefuelingsByCarID, avgConsumption.
 */
public class RefuelingDataTest {

    private RefuelingData data;
    private static final String CAR_ID = "car-ref-test";
    private static final LocalDateTime DT = LocalDateTime.of(2024, 6, 1, 10, 0);

    @Before
    public void setUp() {
        data = new RefuelingData(true);
    }

    // --- addRefueling ---

    @Test
    public void testAddRefueling_success() {
        String err = data.addRefueling(new Refueling(CAR_ID, DT, 10000, 40.0, 15.0, 600.0, true, ""));
        assertEquals("", err);
        assertEquals(1, data.getRowCount());
    }

    @Test
    public void testAddRefueling_zeroLiters_returnsError() {
        String err = data.addRefueling(new Refueling(CAR_ID, DT, 10000, 0.0, 15.0, 0.0, false, ""));
        assertFalse(err.isEmpty());
        assertEquals(0, data.getRowCount());
    }

    @Test
    public void testAddRefueling_nullDate_returnsError() {
        String err = data.addRefueling(new Refueling(CAR_ID, null, 10000, 40.0, 15.0, 600.0, false, ""));
        assertFalse(err.isEmpty());
    }

    @Test
    public void testAddRefueling_negativeOdometer_returnsError() {
        String err = data.addRefueling(new Refueling(CAR_ID, DT, -1, 40.0, 15.0, 600.0, false, ""));
        assertFalse(err.isEmpty());
    }

    // --- updateRefueling ---

    @Test
    public void testUpdateRefueling_changesValues() {
        data.addRefueling(new Refueling(CAR_ID, DT, 10000, 40.0, 15.0, 600.0, false, "old"));
        Refueling r = data.getRefuelingAt(0);
        String err = data.updateRefueling(r, DT, 10500, 50.0, 14.0, 700.0, true, "new");
        assertEquals("", err);
        assertEquals(50.0, data.getRefuelingAt(0).getLiters(), 0.001);
        assertEquals("new", data.getRefuelingAt(0).getComment());
        assertTrue(data.getRefuelingAt(0).isFullTank());
    }

    // --- deleteRefueling ---

    @Test
    public void testDeleteRefueling_removesEntry() {
        data.addRefueling(new Refueling(CAR_ID, DT, 10000, 40.0, 15.0, 600.0, true, ""));
        data.addRefueling(new Refueling(CAR_ID, DT.plusDays(7), 10400, 38.0, 15.0, 570.0, true, ""));
        data.deleteRefueling(data.getRefuelingAt(0));
        assertEquals(1, data.getRowCount());
    }

    // --- deleteRefuelingsByCarID ---

    @Test
    public void testDeleteRefuelingsByCarID_onlyRemovesMatchingCar() {
        data.addRefueling(new Refueling(CAR_ID,   DT, 10000, 40.0, 15.0, 600.0, true, ""));
        data.addRefueling(new Refueling("other-car", DT, 20000, 35.0, 15.0, 525.0, true, ""));
        data.deleteRefuelingsByCarID(CAR_ID);
        assertEquals(1, data.getRowCount());
        assertEquals("other-car", data.getRefuelingAt(0).getCarID());
    }

    // --- avgConsumption ---

    @Test
    public void testAvgConsumption_twoFullTanks() {
        // fill at km 0, then fill 50L at km 500 → 50/500*100 = 10 L/100km
        data.addRefueling(new Refueling(CAR_ID, DT,             0,   40.0, 15.0, 600.0, true, "first fill"));
        data.addRefueling(new Refueling(CAR_ID, DT.plusDays(7), 500, 50.0, 15.0, 750.0, true, "second fill"));
        Double cons = data.avgConsumption(CAR_ID);
        assertNotNull(cons);
        assertEquals(10.0, cons, 0.01);
    }

    @Test
    public void testAvgConsumption_lessThanTwoFullTanks_returnsNull() {
        data.addRefueling(new Refueling(CAR_ID, DT, 10000, 40.0, 15.0, 600.0, true, ""));
        assertNull(data.avgConsumption(CAR_ID));
    }

    @Test
    public void testAvgConsumption_noRefuelings_returnsNull() {
        assertNull(data.avgConsumption(CAR_ID));
    }

    // --- duplicate (overlap) rejection ---

    @Test
    public void testAddRefueling_duplicateOdometer_returnsError() {
        data.addRefueling(new Refueling(CAR_ID, DT, 10000, 40.0, 15.0, 600.0, true, ""));
        // same odometer, different date → rejected
        String err = data.addRefueling(new Refueling(CAR_ID, DT.plusDays(3), 10000, 30.0, 15.0, 450.0, false, ""));
        assertFalse(err.isEmpty());
        assertEquals(1, data.getRowCount());
    }

    @Test
    public void testAddRefueling_duplicateDateTime_returnsError() {
        data.addRefueling(new Refueling(CAR_ID, DT, 10000, 40.0, 15.0, 600.0, true, ""));
        // same date/time, different odometer → rejected
        String err = data.addRefueling(new Refueling(CAR_ID, DT, 10500, 30.0, 15.0, 450.0, false, ""));
        assertFalse(err.isEmpty());
        assertEquals(1, data.getRowCount());
    }

    @Test
    public void testAddRefueling_distinctValues_succeeds() {
        data.addRefueling(new Refueling(CAR_ID, DT, 10000, 40.0, 15.0, 600.0, true, ""));
        String err = data.addRefueling(new Refueling(CAR_ID, DT.plusDays(7), 10400, 38.0, 15.0, 570.0, true, ""));
        assertEquals("", err);
        assertEquals(2, data.getRowCount());
    }

    @Test
    public void testAddRefueling_duplicateOnlyCheckedPerCar() {
        // another car may share the same odometer / date/time
        data.addRefueling(new Refueling(CAR_ID,      DT, 10000, 40.0, 15.0, 600.0, true, ""));
        String err = data.addRefueling(new Refueling("other-car", DT, 10000, 35.0, 15.0, 525.0, true, ""));
        assertEquals("", err);
        assertEquals(2, data.getRowCount());
    }
}
