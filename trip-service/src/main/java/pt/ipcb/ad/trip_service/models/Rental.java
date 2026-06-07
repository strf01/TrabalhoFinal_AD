package pt.ipcb.ad.trip_service.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Rental {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "O ID do utilizador é obrigatório")
    private Long userId;

    @NotBlank(message = "A matrícula do veículo é obrigatória")
    private String vehicleId;   // Matrícula

    @NotNull(message = "A hora de início é obrigatória")
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @NotNull(message = "O preço por minuto é obrigatório")
    @DecimalMin(value = "0.0", message = "O preço por minuto não pode ser negativo")
    private Double pricePerMinute;

    @DecimalMin(value = "0.0", message = "O custo total não pode ser negativo")
    private Double totalCost;

    @NotNull(message = "O estado do aluguer é obrigatório")
    @Enumerated(EnumType.STRING)
    private TripStatus status;
}