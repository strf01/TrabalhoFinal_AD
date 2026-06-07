package pt.ipcb.ad.payment_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

// "name" deve ser igual ao spring.application.name do Auth Service
// "url" é fixo por enquanto (localhost:8082)
@FeignClient(name = "auth-service", url = "http://auth-service:8082")
public interface AuthClient {

    // Chama o endpoint que criámos no UserController
    @PostMapping("/api/users/{userId}/saldo")
    void updateUserBalance(@PathVariable Long userId, @RequestParam("valor") Double valor);
}