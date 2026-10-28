
package rw.auca.publictransport.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import rw.auca.publictransport.entity.Bus;

public interface BusRepository extends JpaRepository<Bus, UUID> {

    // C2: Find buses not assigned to any driver, sorted by bus number.
    @Query("SELECT b FROM Bus b " +
           "WHERE NOT EXISTS (SELECT d FROM Driver d WHERE d.bus = b) " +
           "ORDER BY b.busNumber ASC")
    List<Bus> findFreeBuses();
}
