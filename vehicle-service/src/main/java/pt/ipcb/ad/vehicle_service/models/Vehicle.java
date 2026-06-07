package pt.ipcb.ad.vehicle_service.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor  //Gera construtor vazio (obrigatório para JPA/Hibernate)
@AllArgsConstructor //Gera construtor com todos os argumentos
public class Vehicle {
    @Id
    @NotBlank(message = "A matrícula é obrigatória")
    private String matricula;

    @NotBlank(message = "O modelo é obrigatório")
    private String modelo;

    @NotBlank(message = "A marca é obrigatória")
    private String marca;

    private Double preco;

    @NotNull
    @Min(value = 1, message = "O veículo tem de ter pelo menos 1 lugar")
    private Integer lugares;

    @Min(value = 0, message = "O consumo não pode ser negativo")
    private Integer consumo; //Consumo de combustivel por 100km

    @NotBlank(message = "O tipo de combustível é obrigatório")
    private String combustivel;

    @DecimalMin(value = "-90.0", message = "A latitude deve ser maior que -90")
    @DecimalMax(value = "90.0", message = "A latitude deve ser menor que 90")
    private Double latitude;

    @DecimalMin(value = "-180.0", message = "A longitude deve ser maior que -180")
    @DecimalMax(value = "180.0", message = "A longitude deve ser menor que 180")
    private Double longitude;

    @NotNull(message = "O estado do veículo é obrigatório")
    @Enumerated(EnumType.STRING) // Guarda na BD como texto "DISPONIVEL" ou inves de 0
    private VehicleStatus estado = VehicleStatus.DISPONIVEL; //disponível, em uso, manutenção)
}
