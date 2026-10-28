
package rw.auca.publictransport.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rw.auca.publictransport.entity.Trip;
import rw.auca.publictransport.entity.TripStatus;

public interface TripRepository extends JpaRepository<Trip, UUID> {

    // B2: Find trips by status, earliest date first.
    List<Trip> findByStatusOrderByTripDateAsc(TripStatus status);

    // B3: Find trips between dates, earliest date first.
    List<Trip> findByTripDateBetweenOrderByTripDateAsc(
            LocalDate start,
            LocalDate end);

    // D1: Check whether the driver has a non-cancelled trip on that date.
    boolean existsByDriver_IdAndTripDateAndStatusNot(
            UUID driverId,
            LocalDate tripDate,
            TripStatus status);

    // F1: Count trips grouped by status.
    @Query("""
        SELECT t.status, COUNT(t)
        FROM Trip t
        GROUP BY t.status
        """)
    List<Object[]> countTripsByStatus();

    // F2: Cancel trips for a driver on a particular date.
    // Trips already ARRIVED are excluded.
    @Modifying
    @Query("""
        UPDATE Trip t
        SET t.status = rw.auca.publictransport.entity.TripStatus.CANCELLED
        WHERE t.driver.id = :driverId
          AND t.tripDate = :date
          AND t.status <> rw.auca.publictransport.entity.TripStatus.ARRIVED
        """)
    int cancelTripsForDriverOnDate(
            @Param("driverId") UUID driverId,
            @Param("date") LocalDate date);

    // Dashboard: Count trips scheduled for a specific date.
    long countByTripDate(LocalDate tripDate);

    // Dashboard: Count trips with a specific status.
    long countByStatus(TripStatus status);
}
