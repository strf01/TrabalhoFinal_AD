package pt.ipcb.ad.location_service.services;

import pt.ipcb.ad.location_service.models.RouteInfo;

public interface MapProvider {
    // Calcula rota entre dois pontos
    RouteInfo getRoute(double startLat, double startLon, double endLat, double endLon);

    // Calcula distância em KM (para usar na proximidade)
    double getDistanceKm(double startLat, double startLon, double endLat, double endLon);
}