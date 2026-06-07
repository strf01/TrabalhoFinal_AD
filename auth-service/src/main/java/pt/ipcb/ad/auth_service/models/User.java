package pt.ipcb.ad.auth_service.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.apache.logging.log4j.message.Message;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor  //Gera construtor vazio (obrigatório para JPA/Hibernate)
@AllArgsConstructor //Gera construtor com todos os argumentos
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O username é obrigatória")
    @Column(unique = true)
    private String username;

    @NotBlank(message = "O Nome é obrigatória")
    private String name;

    @NotBlank(message = "A password é obrigatória")
    // Seguranca: a password (hash BCrypt) e aceite no registo/login (entrada),
    // mas NUNCA e devolvida nas respostas JSON da API.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @ElementCollection(fetch = FetchType.EAGER) //Necessario para funcionar com o @CollectionTable
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @NotEmpty(message = "O utilizador tem de ter pelo menos um perfil")
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<UserTypes> role = new HashSet<>();

    @NotNull
    @Min(value = 0, message = "A rating não pode ser negativa")
    private Double rating;
    @NotNull
    @Min(value = 0, message = "O saldo não pode ser negativo")
    private Double balance;

    @Column(nullable = false)
    private Boolean isBlocked = false;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "user_vehicles",           // Nome da tabela auxiliar na BD
            joinColumns = @JoinColumn(name = "user_id") // Liga ao ID do user
    )
    @Column(name = "matricula_veiculo")
    private Set<String> vehicles = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "user_preferences",           // Cria tabela auxiliar na BD
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Enumerated(EnumType.STRING) // Guarda como texto ("NON_SMOKER") e não número (0)
    @Column(name = "preference")
    private Set<UserPreferences> preferences = new HashSet<>();

    //Metodos (razao de estarem aqui: encapsulamento)
    public void addBalance(double valor) {
        this.balance += valor;
    }

    public void addVehicle(String matricula) {
        this.vehicles.add(matricula);
    }

//    @PrePersist
//    public void prePersist() {
//        if (this.balance == null)
//            this.balance = 0.0;
//
//        if (this.rating == null)
//            this.rating = 5.0;
//
//        if (this.role == null || this.role.isEmpty()) {
//            this.role = new HashSet<>();
//            this.role.add(UserTypes.PASSAGEIRO);
//        }
//        if (this.isBlocked == null) this.isBlocked = false;
//    }
}
