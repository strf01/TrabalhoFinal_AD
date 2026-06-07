package pt.ipcb.ad.trip_service.services;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pt.ipcb.ad.trip_service.clients.AuthClient;
import pt.ipcb.ad.trip_service.clients.PaymentClient;
import pt.ipcb.ad.trip_service.clients.VehicleClient;
import pt.ipcb.ad.trip_service.dtos.UserBalanceDTO;
import pt.ipcb.ad.trip_service.dtos.VehicleDTO;
import pt.ipcb.ad.trip_service.models.Rental;
import pt.ipcb.ad.trip_service.models.TripStatus;
import pt.ipcb.ad.trip_service.repositories.RentalRepository;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RentalService {

    private static final Logger log = LoggerFactory.getLogger(RentalService.class);

    private final RentalRepository repository;
    private final PaymentClient paymentClient;
    private final AuthClient authClient;
    private final VehicleClient vehicleClient;

    private static final Double MINIMUM_BALANCE = 5.00;

    // 1. DESBLOQUEAR CARRO (Removemos o 'price' dos argumentos)
    public Rental startRental(Long userId, String matricula) {

        // --- PASSO 0: Ir buscar os dados REAIS do veículo ---
        VehicleDTO vehicle;
        try {
            vehicle = vehicleClient.getVehicle(matricula);
        } catch (Exception e) {
            throw new RuntimeException("Veículo não encontrado ou serviço em baixo.");
        }

        // Verifica se o carro tem preço definido
        if (vehicle.preco() == null) {
            throw new RuntimeException("Este veículo não tem preço definido.");
        }

        // (Opcional) Verifica se está disponível
        if (!"DISPONIVEL".equalsIgnoreCase(vehicle.estado())) {
            throw new RuntimeException("Este veículo não está disponível (Estado: " + vehicle.estado() + ")");
        }


        // --- VERIFICAÇÃO 1: Já tem viagem? ---
        if (repository.findByUserIdAndStatus(userId, TripStatus.EM_USO).isPresent()) {
            throw new RuntimeException("Já tens um veículo desbloqueado!");
        }

        // --- VERIFICAÇÃO 2: Tem saldo suficiente? ---
        try {
            UserBalanceDTO user = authClient.getUserBalance(userId);
            if (user.balance() < MINIMUM_BALANCE) {
                throw new RuntimeException("Saldo insuficiente. Saldo atual: " + user.balance() + "€. Mínimo: " + MINIMUM_BALANCE + "€.");
            }
        } catch (Exception e) {
            if (e.getMessage().contains("Saldo insuficiente")) throw e;
            log.error("Erro ao validar saldo do utilizador {}: {}", userId, e.getMessage());
            throw new RuntimeException("Não foi possível validar o saldo do utilizador.");
        }

        // --- TUDO OK, CRIAR ALUGUER ---
        Rental rental = new Rental();
        rental.setUserId(userId);
        rental.setVehicleId(matricula);
        rental.setPricePerMinute(vehicle.preco());
        rental.setStartTime(LocalDateTime.now());
        rental.setStatus(TripStatus.EM_USO);

        Rental saved = repository.save(rental);

        try {
            vehicleClient.updateStatus(matricula, "EM_USO");
        } catch (Exception e) {
            log.warn("Falha ao atualizar estado do veículo {} para EM_USO: {}", matricula, e.getMessage());
        }

        return saved;
    }

    public Rental endRental(Long rentalId) {
        Rental rental = repository.findById(rentalId)
                .orElseThrow(() -> new RuntimeException("Aluguer não encontrado"));

        if (rental.getStatus() != TripStatus.EM_USO) {
            throw new RuntimeException("Este aluguer já terminou.");
        }

        rental.setEndTime(LocalDateTime.now());

        // 1. Calcular duração exata em minutos (com casas decimais)
        Duration duration = Duration.between(rental.getStartTime(), rental.getEndTime());
        double exactMinutes = duration.toSeconds() / 60.0;

        // --- REMOVIDO O BLOCO DE MÍNIMO 1 MINUTO ---
        // if (exactMinutes < 1.0) exactMinutes = 1.0;

        // Se quiseres apenas proteger contra tempos 0 ou negativos (ex: erro de relógio):
        if (exactMinutes < 0) exactMinutes = 0.0;

        // 2. Calcular custo
        double cost = exactMinutes * rental.getPricePerMinute();

        // 3. Arredondar para 2 casas decimais (Cêntimos)
        cost = Math.round(cost * 100.0) / 100.0;

        // Opcional: Se o valor for muito baixo (ex: 0.00€), cobrar pelo menos 0.01€?
        if (cost < 0.01 && exactMinutes > 0) cost = 0.01;

        rental.setTotalCost(cost);
        rental.setStatus(TripStatus.CONCLUIDO);

        // Pagamento
        try {
            paymentClient.makePayment(new PaymentClient.TransactionRequest(
                    0L, rental.getUserId(), 999L, cost
            ));
        } catch (Exception e) {
            log.error("Erro ao processar pagamento do aluguer {}: {}", rentalId, e.getMessage());
        }

        Rental finalRental = repository.save(rental);

        try {
            vehicleClient.updateStatus(rental.getVehicleId(), "DISPONIVEL");
        } catch (Exception e) {
            log.warn("Falha ao atualizar estado do veículo {} para DISPONIVEL: {}", rental.getVehicleId(), e.getMessage());
        }

        return finalRental;
    }

    public Rental getActiveRental(Long userId) {
        return repository.findByUserIdAndStatus(userId, TripStatus.EM_USO).orElse(null);
    }
}