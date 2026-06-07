package pt.ipcb.ad.trip_service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ipcb.ad.trip_service.models.Rental;
import pt.ipcb.ad.trip_service.services.RentalService;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService service;

    @PostMapping("/start")
    public ResponseEntity<Rental> start(@RequestParam Long userId,
                                        @RequestParam String matricula) {
        return ResponseEntity.ok(service.startRental(userId, matricula));
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<Rental> end(@PathVariable Long id) {
        return ResponseEntity.ok(service.endRental(id));
    }

    @GetMapping("/active/{userId}")
    public ResponseEntity<Rental> getActive(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getActiveRental(userId));
    }
}