package pt.ipcb.ad.payment_service.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pt.ipcb.ad.payment_service.clients.AuthClient;
import pt.ipcb.ad.payment_service.models.Transaction;
import pt.ipcb.ad.payment_service.repositories.TransactionRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final TransactionRepository repository;
    private final AuthClient authClient;

    // 1. PROCESSAR PAGAMENTO REAL (Corrigido para não apagar histórico em caso de erro)
    @Transactional
    public Transaction processPayment(Long tripId, Long passengerId, Long driverId, Double amount) {
        Transaction transaction = new Transaction();
        transaction.setTripId(tripId);
        transaction.setPayerId(passengerId);
        transaction.setPayeeId(driverId);
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());

        try {
            // A. Retira dinheiro do Passageiro
            authClient.updateUserBalance(passengerId, -amount);

            // B. Adiciona dinheiro ao Condutor/Empresa
            authClient.updateUserBalance(driverId, amount);

            transaction.setStatus("COMPLETED");

        } catch (Exception e) {
            // CORREÇÃO: Não lançamos 'throw', apenas guardamos o erro.
            // Assim a transação fica registada na BD como FALHADA em vez de desaparecer.
            transaction.setStatus("FAILED: " + e.getMessage());
            return repository.save(transaction);
        }

        return repository.save(transaction);
    }

    // 2. SIMULAÇÃO DE CUSTOS (Requisito do enunciado)
    // Calcula quanto cada passageiro deve pagar com base na distância e consumo
    public double simulateSplitCost(double distanceKm, double fuelPrice, double consumptionPer100Km, int numPassengers) {
        if (numPassengers <= 0) return 0.0;

        double totalLiters = (distanceKm * consumptionPer100Km) / 100.0;
        double totalCost = totalLiters * fuelPrice;

        // Retorna o valor por pessoa
        return totalCost / numPassengers;
    }

    // 3. HISTÓRICO CORRIGIDO (Sem Duplicados)
    public List<Transaction> getUserHistory(Long userId) {
        // 1. Buscar transações onde o user pagou
        List<Transaction> sent = repository.findByPayerId(userId);

        // 2. Buscar transações onde o user recebeu
        List<Transaction> received = repository.findByPayeeId(userId);

        // 3. Criar uma lista final começando com os pagamentos
        List<Transaction> history = new ArrayList<>(sent);

        // 4. Adicionar os recebimentos APENAS se ainda não estiverem na lista
        // (Isto evita duplicar os Carregamentos de Saldo onde Payer == Payee)
        for (Transaction t : received) {
            boolean jaExiste = history.stream()
                    .anyMatch(h -> h.getId().equals(t.getId()));

            if (!jaExiste) {
                history.add(t);
            }
        }

        return history;
    }

    public Transaction addFunds(Long userId, Double amount) {
        // 1. Comunicar com o Auth Service para atualizar o saldo real
        // O AuthClient já aponta para POST /api/users/{userId}/saldo
        authClient.updateUserBalance(userId, amount);

        // 2. Registar a Transação localmente (para histórico)
        Transaction t = new Transaction();
        t.setTripId(0L);      // 0 representa "Não é viagem"
        t.setPayerId(userId); // O próprio user paga
        t.setPayeeId(userId); // O próprio user recebe (na carteira)
        t.setAmount(amount);
        t.setTimestamp(java.time.LocalDateTime.now());
        t.setStatus("SUCESSO (TOP-UP)");

        return repository.save(t);
    }
    // ADICIONAR ESTE MÉTODO
    @Transactional
    public Transaction processRefund(Long tripId, Long payeeId, Long payerId, Double amount) {
        Transaction t = new Transaction();
        t.setTripId(tripId);
        t.setPayeeId(payeeId); // Passageiro (Recebe)
        t.setPayerId(payerId); // Condutor (Devolve)
        t.setAmount(amount);
        t.setTimestamp(LocalDateTime.now());
        t.setStatus("REFUND");

        try {
            // 1. Tirar do Condutor
            authClient.updateUserBalance(payerId, -amount);
            // 2. Devolver ao Passageiro
            authClient.updateUserBalance(payeeId, amount);
        } catch (Exception e) {
            t.setStatus("FAILED: " + e.getMessage());
        }
        return repository.save(t);
    }
}