package pt.ipcb.ad.location_service.models.mapbox;

import lombok.Data;

@Data
public class MapboxRoute {
    private Double distance; // Vem em metros
    private Double duration; // Vem em segundos
}