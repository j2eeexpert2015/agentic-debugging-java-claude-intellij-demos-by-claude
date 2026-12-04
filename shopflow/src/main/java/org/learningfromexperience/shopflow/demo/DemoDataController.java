package org.learningfromexperience.shopflow.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoDataController {

    private final DemoDataService demoDataService;

    public DemoDataController(DemoDataService demoDataService) {
        this.demoDataService = demoDataService;
    }

    /** 200 READY once the start-up load of the demo data has committed, 503 INITIALIZING before that. */
    @GetMapping("/api/demo/ready")
    public ResponseEntity<Readiness> ready() {
        return demoDataService.isReady()
                ? ResponseEntity.ok(new Readiness("READY"))
                : ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new Readiness("INITIALIZING"));
    }

    @PostMapping("/api/demo/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        demoDataService.reset();
    }

    public record Readiness(String status) {
    }
}
