
package rw.auca.publictransport.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import rw.auca.publictransport.entity.Passenger;
import rw.auca.publictransport.service.PassengerService;

@RestController
@RequestMapping("/api/passengers")
public class PassengerController {

    private final PassengerService service;

    public PassengerController(PassengerService service) {
        this.service = service;
    }

    // Get all passengers
    @GetMapping({"/all", ""})
    public List<Passenger> all() {
        return service.findAll();
    }

    // B1: Find by last name, ignoring case
    @GetMapping("/by-last-name")
    public List<Passenger> byLastName(@RequestParam String lastName) {
        return service.findByLastName(lastName);
    }

    // C4: Find passengers associated with a driver
    @GetMapping("/of-driver/{driverId}")
    public ResponseEntity<?> passengersOfDriver(
            @PathVariable UUID driverId) {
        try {
            return ResponseEntity.ok(
                    service.findPassengersOfDriver(driverId));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ex.getMessage());
        }
    }

    // Get one passenger by UUID
    @GetMapping("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
    public ResponseEntity<Passenger> one(@PathVariable UUID id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Create passenger
    @PostMapping({"/save", ""})
    public ResponseEntity<Passenger> save(
            @RequestBody Passenger entity) {
        entity.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.save(entity));
    }

    // Update passenger
    @PutMapping("/update/{id}")
    public ResponseEntity<Passenger> update(
            @PathVariable UUID id,
            @RequestBody Passenger entity) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        entity.setId(id);
        return ResponseEntity.ok(service.save(entity));
    }

    // Delete passenger
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
