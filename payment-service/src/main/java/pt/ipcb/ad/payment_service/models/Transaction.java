package pt.ipcb.ad.payment_service.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private Long tripId;

    // Quem pagou (Passageiro)
    @NotNull
    private Long payerId;

    // Quem recebeu (Condutor)
    @NotNull
    private Long payeeId;

    @NotNull
    @DecimalMin(value = "0.01", message = "O valor deve ser positivo")
    private Double amount;

    private LocalDateTime timestamp;

    // Sucesso ou Falha
    @Column(length = 2048)
    private String status;
}