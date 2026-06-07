package pt.ipcb.ad.location_service.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pt.ipcb.ad.location_service.models.LocationDTO;
import pt.ipcb.ad.location_service.models.RouteInfo;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {

    // Injeta a Interface (que neste momento usa o MapboxProvider por causa do @Primary)
    private final MapProvider mapProvider;

    // Método chamado pelo Controller para calcular rotas
    public RouteInfo calculateRoute(double lat1, double lon1, double lat2, double lon2) {
        return mapProvider.getRoute(lat1, lon1, lat2, lon2);
    }

    // Método chamado pelo Controller para encontrar o carro mais próximo
    public LocationDTO findNearestVehicle(double userLat, double userLon, List<LocationDTO> vehicles) {
        if (vehicles == null || vehicles.isEmpty()) return null;

        // Usa Java Streams para encontrar o veículo com a menor distância
        return vehicles.stream()
                .min(Comparator.comparingDouble(vehicle ->
                        mapProvider.getDistanceKm(userLat, userLon, vehicle.getLatitude(), vehicle.getLongitude())
                ))
                .orElse(null);
    }
}