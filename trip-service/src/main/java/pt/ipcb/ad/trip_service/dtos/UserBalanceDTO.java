package pt.ipcb.ad.trip_service.dtos;

// Usamos 'record' (Java 17+) para ser mais simples e rápido
public record UserBalanceDTO(Long id, Double balance) {}