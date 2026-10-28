
package rw.auca.publictransport.controller;

import java.util.List;
import java.util.UUID;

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

import rw.auca.publictransport.entity.Driver;
import rw.auca.publictransport.service.DriverService;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    private final DriverService service;

    public DriverController(DriverService service) {
        this.service = service;
    }

    // Get all drivers.
    @GetMapping({"", "/all"})
    public List<Driver> all() {
        return service.findAll();
    }

    // C1: Find drivers by route name.
    @GetMapping("/by-route")
    public List<Driver> byRoute(@RequestParam String name) {
        return service.findDriversByRouteName(name);
    }

    // Get one driver by ID.
    @GetMapping("/{id}")
    public ResponseEntity<Driver> one(@PathVariable UUID id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Save a new driver.
    @PostMapping({"", "/save"})
    public ResponseEntity<Driver> save(@RequestBody Driver entity) {
        entity.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.save(entity));
    }

    // Update an existing driver.
    @PutMapping("/update/{id}")
    public ResponseEntity<Driver> update(
            @PathVariable UUID id,
            @RequestBody Driver entity) {

        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        entity.setId(id);
        return ResponseEntity.ok(service.save(entity));
    }

    // D3: Add a route to a driver.
    @PutMapping("/{driverId}/routes/{routeId}")
    public ResponseEntity<String> addRoute(
            @PathVariable UUID driverId,
            @PathVariable UUID routeId) {
        try {
            return ResponseEntity.ok(
                    service.addRouteToDriver(driverId, routeId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // D4: Change a driver's bus.
    @PatchMapping("/{driverId}/bus")
    public ResponseEntity<String> changeBus(
            @PathVariable UUID driverId,
            @RequestParam String busNumber) {
        try {
            return ResponseEntity.ok(
                    service.changeBus(driverId, busNumber));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Delete a driver.
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
