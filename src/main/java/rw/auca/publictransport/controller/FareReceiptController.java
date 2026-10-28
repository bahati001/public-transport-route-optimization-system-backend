
package rw.auca.publictransport.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import rw.auca.publictransport.entity.FareReceipt;
import rw.auca.publictransport.service.FareReceiptService;

@RestController
@RequestMapping("/api/fare-receipts")
public class FareReceiptController {

    private final FareReceiptService service;

    public FareReceiptController(FareReceiptService service) {
        this.service = service;
    }

    // E1: Write a fare receipt.
    @PostMapping("/save")
    public ResponseEntity<String> save(
            @RequestParam UUID tripId,
            @RequestBody FareReceipt receipt) {
        try {
            service.saveReceipt(tripId, receipt);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Fare receipt saved successfully");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    // E2: Get receipt history by passenger card number.
    @GetMapping("/passenger/{cardNumber}")
    public List<FareReceipt> passengerHistory(
            @PathVariable String cardNumber) {
        return service.findPassengerHistory(cardNumber);
    }

    // E3: Delete a fare receipt.
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {
        try {
            service.deleteReceipt(id);

            return ResponseEntity.ok(
                    "Fare receipt deleted successfully");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }
}
