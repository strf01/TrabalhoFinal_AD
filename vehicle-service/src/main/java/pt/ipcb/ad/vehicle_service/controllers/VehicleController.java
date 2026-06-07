package pt.ipcb.ad.vehicle_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ipcb.ad.vehicle_service.models.Vehicle;
import pt.ipcb.ad.vehicle_service.models.VehicleStatus;
import pt.ipcb.ad.vehicle_service.services.VehicleService;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor // Cria o construtor automaticamente
public class VehicleController {

    private final VehicleService service;

    @PostMapping
    public ResponseEntity<Vehicle> createVehicle(@Valid @RequestBody Vehicle vehicle) {
        Vehicle novoVeiculo = service.createVehicle(vehicle);
        return new ResponseEntity<>(novoVeiculo, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Vehicle>> getAll() {
        return ResponseEntity.ok(service.getAllVehicles());
    }

    // --- CORREÇÃO PRINCIPAL AQUI ---
    // Aceita a matrícula como String na rota
    @GetMapping("/{matricula}")
    public ResponseEntity<Vehicle> getByMatricula(@PathVariable String matricula) {
        // O serviço já lança exceção se não encontrar, ou podes tratar o null aqui
        try {
            return ResponseEntity.ok(service.getVehicleByMatricula(matricula));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/available")
    public ResponseEntity<List<Vehicle>> getAvailable() {
        return ResponseEntity.ok(service.getAvailableVehicles());
    }

    @DeleteMapping("/{matricula}")
    public ResponseEntity<Void> delete(@PathVariable String matricula) {
        service.deleteVehicle(matricula);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{matricula}/location")
    public ResponseEntity<Vehicle> updateLocation(
            @PathVariable String matricula,
            @RequestParam Double lat,
            @RequestParam Double lon) {

        Vehicle vehicle = service.getVehicleByMatricula(matricula);
        if (vehicle == null) return ResponseEntity.notFound().build();

        vehicle.setLatitude(lat);
        vehicle.setLongitude(lon);
        return ResponseEntity.ok(service.updateVehicle(vehicle));
    }

    // MUDANÇA PARA PUT (Evita erro do Feign Client)
    @PutMapping("/{matricula}/status")
    public ResponseEntity<Vehicle> updateStatus(@PathVariable String matricula, @RequestParam String status) {
        Vehicle vehicle = service.getVehicleByMatricula(matricula);
        if (vehicle == null) return ResponseEntity.notFound().build();

        try {
            VehicleStatus newStatus = VehicleStatus.valueOf(status.toUpperCase());
            vehicle.setEstado(newStatus);
            return ResponseEntity.ok(service.updateVehicle(vehicle));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{matricula}/price")
    public ResponseEntity<Vehicle> updatePrice(@PathVariable String matricula, @RequestParam Double price) {
        Vehicle updatedVehicle = service.updateVehiclePrice(matricula, price);
        return ResponseEntity.ok(updatedVehicle);
    }
}