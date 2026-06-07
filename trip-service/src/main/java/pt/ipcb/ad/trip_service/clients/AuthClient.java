package pt.ipcb.ad.trip_service.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pt.ipcb.ad.trip_service.dtos.UserBalanceDTO;

@FeignClient(name = "auth-service", url = "http://auth-service:8082")
public interface AuthClient {

    @GetMapping("/api/users/{id}")
    UserBalanceDTO getUserBalance(@PathVariable Long id);

    // --- NOVO: Buscar nome do utilizador ---
    @GetMapping("/api/users/{id}/name")
    String getUserName(@PathVariable Long id);
}