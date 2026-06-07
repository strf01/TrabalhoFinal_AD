package pt.ipcb.ad.trip_service.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @NotNull(message = "O ID do passageiro é obrigatório")
    private Long passengerId;

    //pode variar dependente de quando entra na viagem
    @NotNull(message = "O preço é obrigatório (mesmo que seja 0)")
    @DecimalMin(value = "0.0", message = "O preço por lugar não pode ser negativo")
    private Double price;

    @NotNull(message = "A latitude de destino é obrigatória")
    @DecimalMin(value = "-90.0", message = "A latitude deve ser maior que -90")
    @DecimalMax(value = "90.0", message = "A latitude deve ser menor que 90")
    private double pickupLat;

    @NotNull(message = "A longitude de destino é obrigatória")
    @DecimalMin(value = "-180.0", message = "A longitude deve ser maior que -180")
    @DecimalMax(value = "180.0", message = "A longitude deve ser menor que 180")
    private double pickupLong;
}
