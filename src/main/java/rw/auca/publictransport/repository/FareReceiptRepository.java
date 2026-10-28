
package rw.auca.publictransport.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rw.auca.publictransport.entity.FareReceipt;
import rw.auca.publictransport.entity.Trip;

public interface FareReceiptRepository
        extends JpaRepository<FareReceipt, UUID> {

    // E2: Find all receipts for a passenger, newest first.
    @Query("""
        SELECT f
        FROM FareReceipt f
        WHERE f.trip.passenger.cardNumber = :cardNumber
        ORDER BY f.issuedDate DESC
        """)
    List<FareReceipt> findPassengerHistory(
            @Param("cardNumber") String cardNumber);

    // E3: Check whether a trip has any fare receipts.
    boolean existsByTrip(Trip trip);
}
