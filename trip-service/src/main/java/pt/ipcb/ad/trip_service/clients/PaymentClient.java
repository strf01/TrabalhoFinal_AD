package pt.ipcb.ad.trip_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(name = "payment-service", url = "http://payment-service:8084")
public interface PaymentClient {
    // Definimos uma classe interna simples para mapear o JSON
    record TransactionRequest(Long tripId, Long payerId, Long payeeId, Double amount) {}

    @PostMapping("/api/payments")
    Object makePayment(@RequestBody TransactionRequest request);

    @PostMapping("/api/payments/refund")
    void makeRefund(@RequestBody TransactionRequest request);
}