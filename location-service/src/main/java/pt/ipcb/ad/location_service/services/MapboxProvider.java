package pt.ipcb.ad.location_service.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import pt.ipcb.ad.location_service.models.RouteInfo;
import pt.ipcb.ad.location_service.models.mapbox.MapboxResponse;

@Service
@Primary // <--- Isto diz ao Spring: "Usa ESTE mapa por defeito, ignora o Haversine"
@RequiredArgsConstructor
public class MapboxProvider implements MapProvider {

    // Lê a chave do application.properties
    @Value("${mapbox.token}")
    private String mapboxToken;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String MAPBOX_URL = "https://api.mapbox.com/directions/v5/mapbox/driving/{lon1},{lat1};{lon2},{lat2}?access_token={token}&overview=false";

    @Override
    public RouteInfo getRoute(double startLat, double startLon, double endLat, double endLon) {
        // Chamada à API
        MapboxResponse response = restTemplate.getForObject(
                MAPBOX_URL,
                MapboxResponse.class,
                startLon, startLat, endLon, endLat, mapboxToken // Ordem: Lon, Lat!
        );

        if (response != null && response.getRoutes() != null && !response.getRoutes().isEmpty()) {
            // Mapbox devolve metros e segundos. Convertemos para Km e Minutos.
            double meters = response.getRoutes().get(0).getDistance();
            double seconds = response.getRoutes().get(0).getDuration();

            return new RouteInfo(meters / 1000.0, seconds / 60.0);
        }

        // Se falhar, devolve 0 ou lança erro
        return new RouteInfo(0.0, 0.0);
    }

    @Override
    public double getDistanceKm(double startLat, double startLon, double endLat, double endLon) {
        // Reutilizamos a rota para obter a distância precisa pelas estradas
        return getRoute(startLat, startLon, endLat, endLon).getDistanceKm();
    }
}