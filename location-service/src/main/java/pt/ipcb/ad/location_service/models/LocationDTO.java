package pt.ipcb.ad.location_service.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationDTO {
    private String id; // Matrícula ou ID do User
    private double latitude;
    private double longitude;
}