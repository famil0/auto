package hu.famil.auto;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;

/**
 * Tests for the Trip model class.
 * Covers: distanceKM, durationHours, avgSpeedKmh.
 */
public class TripTest {

    private static final String CAR_ID = "test-car-1";

    // --- distanceKM ---

    @Test
    public void testDistanceKM_normalTrip() {
        Trip trip = new Trip(CAR_ID, 100, 250,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 9, 30), "");
        assertEquals(150, trip.distanceKM());
    }

    @Test
    public void testDistanceKM_zeroDistance() {
        Trip trip = new Trip(CAR_ID, 500, 500,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 8, 10), "");
        assertEquals(0, trip.distanceKM());
    }

    // --- durationHours ---

    @Test
    public void testDurationHours_twoHours() {
        Trip trip = new Trip(CAR_ID, 0, 200,
                LocalDateTime.of(2024, 3, 15, 10, 0),
                LocalDateTime.of(2024, 3, 15, 12, 0), "");
        assertEquals(2.0, trip.durationHours(), 0.001);
    }

    @Test
    public void testDurationHours_ninetyMinutes() {
        Trip trip = new Trip(CAR_ID, 0, 100,
                LocalDateTime.of(2024, 3, 15, 8, 0),
                LocalDateTime.of(2024, 3, 15, 9, 30), "");
        assertEquals(1.5, trip.durationHours(), 0.001);
    }

    @Test
    public void testDurationHours_nullStartTime() {
        Trip trip = new Trip(CAR_ID, 0, 100, null,
                LocalDateTime.of(2024, 3, 15, 9, 0), "");
        assertNull(trip.durationHours());
    }

    @Test
    public void testDurationHours_nullEndTime() {
        Trip trip = new Trip(CAR_ID, 0, 100,
                LocalDateTime.of(2024, 3, 15, 8, 0), null, "");
        assertNull(trip.durationHours());
    }

    @Test
    public void testDurationHours_endBeforeStart_returnsNull() {
        Trip trip = new Trip(CAR_ID, 0, 100,
                LocalDateTime.of(2024, 3, 15, 10, 0),
                LocalDateTime.of(2024, 3, 15,  9, 0), "");
        assertNull(trip.durationHours());
    }

    // --- avgSpeedKmh ---

    @Test
    public void testAvgSpeedKmh_100kmh() {
        // 100 km in exactly 1 hour → 100 km/h
        Trip trip = new Trip(CAR_ID, 0, 100,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 9, 0), "");
        assertEquals(100.0, trip.avgSpeedKmh(), 0.01);
    }

    @Test
    public void testAvgSpeedKmh_nullWhenNoDuration() {
        Trip trip = new Trip(CAR_ID, 0, 100, null, null, "");
        assertNull(trip.avgSpeedKmh());
    }

    @Test
    public void testAvgSpeedKmh_correctCalculation() {
        // 180 km in 2 hours → 90 km/h
        Trip trip = new Trip(CAR_ID, 1000, 1180,
                LocalDateTime.of(2024, 5, 10,  6, 0),
                LocalDateTime.of(2024, 5, 10,  8, 0), "highway");
        assertEquals(90.0, trip.avgSpeedKmh(), 0.01);
    }
}
