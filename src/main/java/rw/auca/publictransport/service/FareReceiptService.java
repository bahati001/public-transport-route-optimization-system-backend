
package rw.auca.publictransport.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rw.auca.publictransport.entity.FareReceipt;
import rw.auca.publictransport.entity.Trip;
import rw.auca.publictransport.entity.TripStatus;
import rw.auca.publictransport.repository.FareReceiptRepository;
import rw.auca.publictransport.repository.TripRepository;

@Service
public class FareReceiptService extends AbstractCrudService<FareReceipt> {

    private final FareReceiptRepository receiptRepository;
    private final TripRepository tripRepository;

    public FareReceiptService(
            FareReceiptRepository receiptRepository,
            TripRepository tripRepository) {
        super(receiptRepository);
        this.receiptRepository = receiptRepository;
        this.tripRepository = tripRepository;
    }

    // E1: Save a receipt only when the trip has ARRIVED.
    @Transactional
    public FareReceipt saveReceipt(UUID tripId, FareReceipt receipt) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The trip with that id does not exist"));

        if (trip.getStatus() != TripStatus.ARRIVED) {
            throw new IllegalStateException(
                    "Fare receipts are only for ARRIVED trips");
        }

        receipt.setId(null);
        receipt.setIssuedDate(LocalDate.now());
        receipt.setTrip(trip);

        return receiptRepository.save(receipt);
    }

    // E2: Find receipts belonging to a passenger, newest first.
    public List<FareReceipt> findPassengerHistory(String cardNumber) {
        return receiptRepository.findPassengerHistory(cardNumber);
    }

    // E3: Delete a receipt by its ID.
    @Transactional
    public void deleteReceipt(UUID id) {
        FareReceipt receipt = receiptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The fare receipt with that id does not exist"));

        receiptRepository.delete(receipt);
    }
}
