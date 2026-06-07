package pt.ipcb.ad.trip_service.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "O ID do condutor é obrigatório")
    private Long driverId;

    @NotBlank(message = "A matrícula do veículo é obrigatória")
    private String vehicleId;

    @NotNull(message = "A data e hora de partida são obrigatórias")
    @FutureOrPresent(message = "A data de partida não pode ser no passado")
    private LocalDateTime departureTime;

    //Localizacao inicial
    @NotNull(message = "A latitude de partida é obrigatória")
    @DecimalMin(value = "-90.0", message = "A latitude deve ser maior que -90")
    @DecimalMax(value = "90.0", message = "A latitude deve ser menor que 90")
    private Double startLat;

    @NotNull(message = "A longitude de partida é obrigatória")
    @DecimalMin(value = "-180.0", message = "A longitude deve ser maior que -180")
    @DecimalMax(value = "180.0", message = "A longitude deve ser menor que 180")
    private Double startLong;

    @NotBlank(message = "O nome do local de partida é obrigatório")
    private String startLocationName;

    //Localizacao final
    @NotNull(message = "A latitude de destino é obrigatória")
    @DecimalMin(value = "-90.0", message = "A latitude deve ser maior que -90")
    @DecimalMax(value = "90.0", message = "A latitude deve ser menor que 90")
    private Double endLat;

    @NotNull(message = "A longitude de destino é obrigatória")
    @DecimalMin(value = "-180.0", message = "A longitude deve ser maior que -180")
    @DecimalMax(value = "180.0", message = "A longitude deve ser menor que 180")
    private Double endLong;

    @NotBlank(message = "O nome do local de destino é obrigatório")
    private String endLocationName;

    @Min(value = 1, message = "A viagem tem de ter pelo menos 1 lugar disponível")
    private Integer availableSeats;

    @DecimalMin(value = "0.0", message = "O preço por lugar não pode ser negativo")
    private Double pricePerSeat;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "O estado da viagem é obrigatório")
    private TripStatus status = TripStatus.ABERTO;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Booking> bookings = new ArrayList<>();
}