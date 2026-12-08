package hu.famil.auto;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;

/**
 * Tests for CarData.
 * Covers: addCar (success + duplicate plate + blank fields),
 *         updateCar, deleteCar, getCarAt, getCurrentKM.
 */
public class CarDataTest {

    private CarData carData;
    private TripData tripData;
    private RefuelingData refuelingData;

    @Before
    public void setUp() {
        carData       = new CarData(true);
        tripData      = new TripData(true);
        refuelingData = new RefuelingData(true);
        carData.setDependencies(tripData, refuelingData);
    }

    // --- addCar ---

    @Test
    public void testAddCar_success() {
        String err = carData.addCar(new Car("id1", "Toyota", "Corolla", 2020, "AA-001", 0));
        assertEquals("", err);
        assertEquals(1, carData.getRowCount());
    }

    @Test
    public void testAddCar_duplicateLicensePlate_returnsError() {
        carData.addCar(new Car("id1", "Toyota", "Corolla", 2020, "AA-001", 0));
        String err = carData.addCar(new Car("id2", "Honda", "Civic", 2021, "AA-001", 0));
        assertFalse(err.isEmpty());
        assertEquals(1, carData.getRowCount());
    }

    @Test
    public void testAddCar_blankBrand_returnsError() {
        String err = carData.addCar(new Car("id1", "", "Corolla", 2020, "BB-002", 0));
        assertFalse(err.isEmpty());
        assertEquals(0, carData.getRowCount());
    }

    @Test
    public void testAddCar_invalidYear_returnsError() {
        String err = carData.addCar(new Car("id1", "Toyota", "Corolla", 1800, "CC-003", 0));
        assertFalse(err.isEmpty());
    }

    @Test
    public void testAddCar_negativeStartingKM_returnsError() {
        String err = carData.addCar(new Car("id1", "Toyota", "Corolla", 2020, "DD-004", -1));
        assertFalse(err.isEmpty());
    }

    // --- updateCar ---

    @Test
    public void testUpdateCar_success() {
        carData.addCar(new Car("id1", "Toyota", "Corolla", 2020, "EE-005", 0));
        Car car = carData.getCarAt(0);
        // change brand, type, year, starting KM – keep same plate (own car, not duplicate)
        String err = carData.updateCar(car, "Honda", "Civic", 2021, "EE-005", 500);
        assertEquals("", err);
        assertEquals("Honda", carData.getCarAt(0).getBrand());
    }

    @Test
    public void testUpdateCar_duplicatePlateOnOtherCar_returnsError() {
        carData.addCar(new Car("id1", "Toyota", "Corolla", 2020, "FF-006", 0));
        carData.addCar(new Car("id2", "Honda",  "Civic",   2021, "GG-007", 0));
        Car first = carData.getCarAt(0);
        String err = carData.updateCar(first, "Toyota", "Corolla", 2020, "GG-007", 0);
        assertFalse(err.isEmpty());
    }

    // --- deleteCar ---

    @Test
    public void testDeleteCar_reducesCount() {
        carData.addCar(new Car("id1", "Toyota", "Corolla", 2020, "HH-008", 0));
        carData.addCar(new Car("id2", "Honda",  "Civic",   2021, "II-009", 0));
        carData.deleteCar(carData.getCarAt(0));
        assertEquals(1, carData.getRowCount());
    }

    // --- getCurrentKM ---

    @Test
    public void testGetCurrentKM_usesStartingKMWhenNoTrips() {
        carData.addCar(new Car("id1", "Toyota", "Corolla", 2020, "JJ-010", 12000));
        Car car = carData.getCarAt(0);
        assertEquals(12000, carData.getCurrentKM(car));
    }

    @Test
    public void testGetCurrentKM_usesMaxTripEndKM() {
        carData.addCar(new Car("id1", "Toyota", "Corolla", 2020, "KK-011", 10000));
        Car car = carData.getCarAt(0);
        tripData.addTrip(new Trip(car.getID(), 10000, 10200,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 9, 0), ""));
        tripData.addTrip(new Trip(car.getID(), 10200, 10350,
                LocalDateTime.of(2024, 1, 2, 8, 0),
                LocalDateTime.of(2024, 1, 2, 9, 0), ""));
        assertEquals(10350, carData.getCurrentKM(car));
    }

    @Test
    public void testGetCurrentKM_usesRefuelingOdometerIfHigher() {
        carData.addCar(new Car("id1", "Toyota", "Corolla", 2020, "LL-012", 5000));
        Car car = carData.getCarAt(0);
        tripData.addTrip(new Trip(car.getID(), 5000, 5100,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 9, 0), ""));
        refuelingData.addRefueling(new Refueling(car.getID(),
                LocalDateTime.of(2024, 1, 2, 10, 0),
                5300, 40.0, 15.0, 600.0, true, ""));
        assertEquals(5300, carData.getCurrentKM(car));
    }

    // --- overlapping trip rejection ---

    @Test
    public void testAddTrip_overlappingInterval_returnsError() {
        String carId = "car-overlap";
        tripData.addTrip(new Trip(carId, 0, 100,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 10, 0), ""));
        // starts at 09:00, inside the existing 08:00–10:00 interval
        String err = tripData.addTrip(new Trip(carId, 100, 200,
                LocalDateTime.of(2024, 1, 1, 9, 0),
                LocalDateTime.of(2024, 1, 1, 11, 0), ""));
        assertFalse(err.isEmpty());
    }

    @Test
    public void testAddTrip_nonOverlappingInterval_succeeds() {
        String carId = "car-nooverlap";
        tripData.addTrip(new Trip(carId, 0, 100,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 10, 0), ""));
        // starts exactly when the previous ended – no overlap
        String err = tripData.addTrip(new Trip(carId, 100, 200,
                LocalDateTime.of(2024, 1, 1, 10, 0),
                LocalDateTime.of(2024, 1, 1, 12, 0), ""));
        assertEquals("", err);
    }

    @Test
    public void testAddTrip_overlappingKmRange_returnsError() {
        String carId = "car-km-overlap";
        tripData.addTrip(new Trip(carId, 55300, 55400,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 10, 0), ""));
        // km range 55340–55380 sits inside 55300–55400 (different time, still rejected)
        String err = tripData.addTrip(new Trip(carId, 55340, 55380,
                LocalDateTime.of(2024, 2, 1, 8, 0),
                LocalDateTime.of(2024, 2, 1, 10, 0), ""));
        assertFalse(err.isEmpty());
    }

    @Test
    public void testAddTrip_overlapOnlyCheckedPerCar() {
        // two different cars can have overlapping intervals
        tripData.addTrip(new Trip("car-A", 0, 100,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 10, 0), ""));
        String err = tripData.addTrip(new Trip("car-B", 0, 100,
                LocalDateTime.of(2024, 1, 1, 8, 0),
                LocalDateTime.of(2024, 1, 1, 10, 0), ""));
        assertEquals("", err);
    }
}
