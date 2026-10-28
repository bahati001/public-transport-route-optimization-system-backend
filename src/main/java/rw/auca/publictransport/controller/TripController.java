
package rw.auca.publictransport.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import rw.auca.publictransport.entity.Trip;
import rw.auca.publictransport.entity.TripStatus;
import rw.auca.publictransport.service.TripService;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService service;

    public TripController(TripService service) {
        this.service = service;
    }

    // Get all trips
    @GetMapping({"", "/all"})
    public List<Trip> all() {
        return service.findAll();
    }

    // Bonus: Get trips page by page
    @GetMapping("/page")
    public ResponseEntity<Page<Trip>> getTripsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "tripDate,desc") String sort) {

        if (page < 0 || size < 1) {
            return ResponseEntity.badRequest().build();
        }

        String[] sortParts = sort.split(",", 2);
        String sortField = sortParts[0].trim();

        if (sortField.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Sort.Direction direction;

        try {
            direction = sortParts.length > 1
                    ? Sort.Direction.fromString(sortParts[1].trim())
                    : Sort.Direction.DESC;
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortField));

        return ResponseEntity.ok(service.getTripsPage(pageable));
    }

    // Get one trip by UUID
    @GetMapping("/{id}")
    public ResponseEntity<Trip> one(@PathVariable UUID id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // D1: Save a new trip with validation
    @PostMapping({"", "/save"})
    public ResponseEntity<?> save(@RequestBody Trip entity) {
        try {
            Trip saved = service.saveSafeTrip(entity);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Update a trip while preserving its current status
    @PutMapping("/update/{id}")
    public ResponseEntity<Trip> update(
            @PathVariable UUID id,
            @RequestBody Trip entity) {

        var existingTrip = service.findById(id);

        if (existingTrip.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        entity.setId(id);
        entity.setStatus(existingTrip.get().getStatus());

        return ResponseEntity.ok(service.save(entity));
    }

    // D2: Update trip status using permitted transitions
    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(
            @PathVariable UUID id,
            @RequestParam TripStatus status) {

        try {
            var updatedTrip = service.updateStatus(id, status);

            if (updatedTrip.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("The trip with that id does not exist");
            }

            return ResponseEntity.ok(
                    "Trip status updated successfully");

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // E3: Prevent deleting trips that have fare receipts
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {
        try {
            boolean deleted = service.deleteTripSafely(id);

            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("The trip with that id does not exist");
            }

            return ResponseEntity.noContent().build();

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("That trip has fare receipts, delete them first");
        }
    }

    // B2: Find trips by status
    @GetMapping("/by-status")
    public ResponseEntity<?> byStatus(
            @RequestParam(name = "status", required = false) String status) {

        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Missing required parameter: status");
        }

        try {
            TripStatus tripStatus =
                    TripStatus.valueOf(status.trim().toUpperCase());

            return ResponseEntity.ok(service.findByStatus(tripStatus));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body("Invalid status. Use BOOKED, BOARDED, ARRIVED, or CANCELLED.");
        }
    }

    // B3: Find trips between two dates
    @GetMapping("/between")
    public List<Trip> between(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate start,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate end) {

        return service.findBetween(start, end);
    }

    // F1: Get the number of trips grouped by status
    @GetMapping("/stats/by-status")
    public ResponseEntity<List<Object[]>> getTripsByStatus() {
        return ResponseEntity.ok(service.getTripsByStatus());
    }

    // F2: Cancel a driver's trips on a specific date
    @PatchMapping("/cancel-day")
    public ResponseEntity<String> cancelTripsForDay(
            @RequestParam UUID driverId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        int cancelled =
                service.cancelDriverTripsForDay(driverId, date);

        return ResponseEntity.ok(cancelled + " trips cancelled");
    }
}
