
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
import org.springframework.web.bind.annotation.RestController;

import rw.auca.publictransport.entity.Route;
import rw.auca.publictransport.service.RouteService;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    private final RouteService service;

    public RouteController(RouteService service) {
        this.service = service;
    }

    // Get all routes
    @GetMapping({"/all", ""})
    public List<Route> all() {
        return service.findAll();
    }

    // C3: Find routes that no driver holds
    @GetMapping("/unused")
    public List<Route> findUnusedRoutes() {
        return service.findUnusedRoutes();
    }

    // Get one route by UUID
    @GetMapping("/{id:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
    public ResponseEntity<Route> one(@PathVariable UUID id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Create a route
    @PostMapping({"/save", ""})
    public ResponseEntity<Route> save(@RequestBody Route entity) {
        entity.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.save(entity));
    }

    // Update a route
    @PutMapping("/update/{id}")
    public ResponseEntity<Route> update(
            @PathVariable UUID id,
            @RequestBody Route entity) {

        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        entity.setId(id);
        return ResponseEntity.ok(service.save(entity));
    }

    // Delete a route
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
