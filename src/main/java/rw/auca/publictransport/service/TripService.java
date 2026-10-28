
package rw.auca.publictransport.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rw.auca.publictransport.entity.Trip;
import rw.auca.publictransport.entity.TripStatus;
import rw.auca.publictransport.repository.FareReceiptRepository;
import rw.auca.publictransport.repository.TripRepository;

@Service
public class TripService extends AbstractCrudService<Trip> {

    private final TripRepository tripRepository;
    private final FareReceiptRepository fareReceiptRepository;

    public TripService(
            TripRepository repository,
            FareReceiptRepository fareReceiptRepository) {

        super(repository);
        this.tripRepository = repository;
        this.fareReceiptRepository = fareReceiptRepository;
    }

    // D1: Validate and save a new trip.
    public Trip saveSafeTrip(Trip trip) {
        trip.setId(null);
        return save(trip);
    }

    // D1: Validate trips before saving.
    @Override
    public Trip save(Trip trip) {

        if (trip.getId() == null) {

            if (trip.getTripDate() == null) {
                throw new IllegalArgumentException(
                        "Trip date is required");
            }

            if (trip.getTripDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Trip date cannot be in the past");
            }

            if (trip.getDriver() == null
                    || trip.getDriver().getId() == null) {
                throw new IllegalArgumentException(
                        "A driver is required");
            }

            boolean alreadyBooked =
                    tripRepository.existsByDriver_IdAndTripDateAndStatusNot(
                            trip.getDriver().getId(),
                            trip.getTripDate(),
                            TripStatus.CANCELLED);

            if (alreadyBooked) {
                throw new IllegalStateException(
                        "Driver already has a trip on that date");
            }

            trip.setStatus(TripStatus.BOOKED);
        }

        return tripRepository.save(trip);
    }

    // B2: Find trips by status.
    public List<Trip> findByStatus(TripStatus status) {
        return tripRepository.findByStatusOrderByTripDateAsc(status);
    }

    // B3: Find trips between dates.
    public List<Trip> findBetween(
            LocalDate start,
            LocalDate end) {

        return tripRepository.findByTripDateBetweenOrderByTripDateAsc(
                start, end);
    }

    // D2: Update status only when the transition is permitted.
    public Optional<Trip> updateStatus(
            UUID id,
            TripStatus newStatus) {

        Optional<Trip> optionalTrip = tripRepository.findById(id);

        if (optionalTrip.isEmpty()) {
            return Optional.empty();
        }

        Trip trip = optionalTrip.get();
        TripStatus currentStatus = trip.getStatus();

        boolean allowed =
                (currentStatus == TripStatus.BOOKED
                        && (newStatus == TripStatus.BOARDED
                        || newStatus == TripStatus.CANCELLED))
                ||
                (currentStatus == TripStatus.BOARDED
                        && (newStatus == TripStatus.ARRIVED
                        || newStatus == TripStatus.CANCELLED));

        if (!allowed) {
            throw new IllegalStateException(
                    "Cannot change status from "
                            + currentStatus + " to " + newStatus);
        }

        trip.setStatus(newStatus);
        return Optional.of(tripRepository.save(trip));
    }

    // E3: Check whether a trip has fare receipts.
    public boolean hasFareReceipts(UUID tripId) {
        return tripRepository.findById(tripId)
                .map(fareReceiptRepository::existsByTrip)
                .orElse(false);
    }

    // E3: Prevent deleting a trip while it has receipts.
    @Transactional
    public boolean deleteTripSafely(UUID tripId) {

        Optional<Trip> optionalTrip = tripRepository.findById(tripId);

        if (optionalTrip.isEmpty()) {
            return false;
        }

        Trip trip = optionalTrip.get();

        if (fareReceiptRepository.existsByTrip(trip)) {
            throw new IllegalStateException(
                    "That trip has fare receipts, delete them first");
        }

        tripRepository.delete(trip);
        return true;
    }

    // F1: Get the number of trips grouped by status.
    public List<Object[]> getTripsByStatus() {
        return tripRepository.countTripsByStatus();
    }

    // F2: Cancel a driver's trips for a date, excluding ARRIVED trips.
    @Transactional
    public int cancelDriverTripsForDay(UUID driverId, LocalDate date) {
        return tripRepository.cancelTripsForDriverOnDate(
                driverId, date);
    }

    // Bonus: Get trips page by page.
    public Page<Trip> getTripsPage(Pageable pageable) {
        return tripRepository.findAll(pageable);
    }
}
