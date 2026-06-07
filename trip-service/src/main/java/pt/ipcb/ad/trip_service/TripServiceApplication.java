package pt.ipcb.ad.trip_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
// Adiciona isto para o Spring encontrar o PaymentClient
@EnableFeignClients(basePackages = "pt.ipcb.ad.trip_service.clients")
public class TripServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TripServiceApplication.class, args);
	}
}