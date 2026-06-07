package pt.ipcb.ad.location_service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ipcb.ad.location_service.models.LocationDTO;
import pt.ipcb.ad.location_service.models.RouteInfo;
import pt.ipcb.ad.location_service.services.LocationService;

import java.util.List;

@RestController
@RequestMapping("/api/location")
@RequiredArgsConstructor

public class LocationController {

    private final LocationService service;

    // 1. Rota e Distância
    @GetMapping("/route")
    public ResponseEntity<RouteInfo> getRoute(
            @RequestParam double lat1, @RequestParam double lon1,
            @RequestParam double lat2, @RequestParam double lon2) {
        return ResponseEntity.ok(service.calculateRoute(lat1, lon1, lat2, lon2));
    }

    // 2. Encontrar Veículo Mais Próximo (POST porque enviamos uma lista grande)
    // O VehicleService chama isto enviando a lista de carros disponíveis.
    @PostMapping("/nearest")
    public ResponseEntity<LocationDTO> getNearest(
            @RequestParam double userLat,
            @RequestParam double userLon,
            @RequestBody List<LocationDTO> vehicles) {
        return ResponseEntity.ok(service.findNearestVehicle(userLat, userLon, vehicles));
    }
}