package pt.ipcb.ad.trip_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import pt.ipcb.ad.trip_service.dtos.VehicleDTO;

@FeignClient(name = "vehicle-service", url = "http://vehicle-service:8081")
public interface VehicleClient {

    @GetMapping("/api/vehicles/{matricula}")
    VehicleDTO getVehicle(@PathVariable("matricula") String matricula);

    // CORREÇÃO: Mudámos de @PatchMapping para @PutMapping
    @PutMapping("/api/vehicles/{matricula}/status")
    void updateStatus(@PathVariable("matricula") String matricula, @RequestParam("status") String status);
}