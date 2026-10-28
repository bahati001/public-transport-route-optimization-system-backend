
package rw.auca.publictransport.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rw.auca.publictransport.entity.Passenger;

public interface PassengerRepository
        extends JpaRepository<Passenger, UUID> {

    // B1: Find passengers by last name, ignoring case,
    // ordered by first name
    List<Passenger> findByLastNameIgnoreCaseOrderByFirstNameAsc(
            String lastName);

    // C4: Find distinct passengers who travelled with a driver
    @Query("SELECT DISTINCT t.passenger FROM Trip t " +
           "WHERE t.driver.id = :driverId")
    List<Passenger> findPassengersOfDriver(
            @Param("driverId") UUID driverId);
}

