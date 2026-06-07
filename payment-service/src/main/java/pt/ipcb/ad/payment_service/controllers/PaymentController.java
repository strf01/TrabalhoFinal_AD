package pt.ipcb.ad.payment_service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ipcb.ad.payment_service.models.Transaction;
import pt.ipcb.ad.payment_service.services.PaymentService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor

public class PaymentController {

    private final PaymentService service;

    // POST: Realizar um pagamento
    // Exemplo JSON: { "tripId": 1, "payerId": 2, "payeeId": 1, "amount": 15.50 }
    @PostMapping
    public ResponseEntity<Transaction> makePayment(@RequestBody Transaction request) {
        return ResponseEntity.ok(
                service.processPayment(
                        request.getTripId(),
                        request.getPayerId(),
                        request.getPayeeId(),
                        request.getAmount()
                )
        );
    }

    // GET: Simular custos (Calculadora)
    @GetMapping("/simulate")
    public ResponseEntity<Double> simulate(
            @RequestParam double distance,
            @RequestParam double price,
            @RequestParam double consumption,
            @RequestParam int passengers) {
        return ResponseEntity.ok(service.simulateSplitCost(distance, price, consumption, passengers));
    }

    @PostMapping("/topup")
    public ResponseEntity<Transaction> topUp(@RequestParam Long userId, @RequestParam Double amount) {
        return ResponseEntity.ok(service.addFunds(userId, amount));
    }

    // GET: Histórico de um utilizador
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<Transaction>> getHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getUserHistory(userId));
    }

    // ADICIONAR ESTE ENDPOINT
    @PostMapping("/refund")
    public ResponseEntity<Transaction> refundPayment(@RequestBody Transaction request) {
        return ResponseEntity.ok(
                service.processRefund(
                        request.getTripId(),
                        request.getPayeeId(), // Passageiro
                        request.getPayerId(), // Condutor
                        request.getAmount()
                )
        );
    }

}