package pt.ipcb.ad.location_service.models.mapbox;

import lombok.Data;
import java.util.List;

@Data
public class MapboxResponse {
    private List<MapboxRoute> routes;
}