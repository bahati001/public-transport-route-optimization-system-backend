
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

import rw.auca.publictransport.entity.Bus;
import rw.auca.publictransport.service.BusService;

@RestController
@RequestMapping("/api/buses")
public class BusController {

    private final BusService service;

    public BusController(BusService service) {
        this.service = service;
    }

    @GetMapping({"/all", ""})
    public List<Bus> all() {
        return service.findAll();
    }

    // C2: Find all buses without an assigned driver.
    @GetMapping("/free")
    public List<Bus> freeBuses() {
        return service.findFreeBuses();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bus> one(@PathVariable UUID id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping({"/save", ""})
    public ResponseEntity<Bus> save(@RequestBody Bus entity) {
        entity.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.save(entity));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Bus> update(
            @PathVariable UUID id,
            @RequestBody Bus entity) {

        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        entity.setId(id);
        return ResponseEntity.ok(service.save(entity));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
