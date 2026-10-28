package rw.auca.publictransport.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** A small startup check. Implement the project endpoints as you work through the paper. */
@RestController
public class StatusController {

    @GetMapping("/api/status")
    public Map<String, String> status() {
        return Map.of(
                "project", "Public Transport Route Optimization System",
                "status", "running",
                "nextStep", "Implement the endpoints in IMPLEMENTATION_CHECKLIST.md"
        );
    }
}
