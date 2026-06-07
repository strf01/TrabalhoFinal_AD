package pt.ipcb.ad.trip_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ipcb.ad.trip_service.models.*;
import pt.ipcb.ad.trip_service.services.TripService;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService service;

    @PostMapping
    public ResponseEntity<Trip> createTrip(@Valid @RequestBody Trip trip) {
        return new ResponseEntity<>(service.createTrip(trip), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Trip>> getTrips(@RequestParam(required = false) String destination) {
        if (destination != null && !destination.isEmpty()) {
            return ResponseEntity.ok(service.searchTripsByDestination(destination));
        }
        return ResponseEntity.ok(service.getOpenTrips());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trip> getTrip(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTripById(id));
    }

    // --- ESTE ERA O ENDPOINT QUE FALTAVA (RESOLVE O 404) ---
    @GetMapping("/booked/{userId}")
    public ResponseEntity<List<Trip>> getBookedTrips(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getTripsBookedByUser(userId));
    }
    // -------------------------------------------------------

    @PostMapping("/{id}/book")
    public ResponseEntity<Booking> bookTrip(@PathVariable Long id, @RequestBody Booking booking) {
        return new ResponseEntity<>(service.createBooking(id, booking), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Trip> updateStatus(@PathVariable Long id, @RequestParam TripStatus status) {
        return ResponseEntity.ok(service.updateTripStatus(id, status));
    }

    @GetMapping("/{id}/passengers")
    public ResponseEntity<List<String>> getPassengers(@PathVariable Long id) {
        return ResponseEntity.ok(service.getTripPassengers(id));
    }

    // DELETE para cancelar reserva
    @DeleteMapping("/{tripId}/book/{passengerId}")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long tripId, @PathVariable Long passengerId) {
        service.cancelBooking(tripId, passengerId);
        return ResponseEntity.noContent().build();
    }
}