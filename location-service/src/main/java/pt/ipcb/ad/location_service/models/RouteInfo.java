package pt.ipcb.ad.location_service.models;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RouteInfo {
    private double distanceKm;
    private double durationMinutes;
}