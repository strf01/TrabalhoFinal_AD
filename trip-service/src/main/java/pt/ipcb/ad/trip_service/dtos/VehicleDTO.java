package pt.ipcb.ad.trip_service.dtos;

// Usamos record para ser simples. O nome dos campos tem de bater certo com o VehicleService.
public record VehicleDTO(
        String matricula,
        Double preco,    // O tal preço que definimos no VehicleService
        String estado, // Útil para saber se está DISPONIVEL
        Integer lugares
) {}