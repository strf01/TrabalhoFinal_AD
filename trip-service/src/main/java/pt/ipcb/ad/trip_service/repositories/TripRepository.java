package pt.ipcb.ad.trip_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ipcb.ad.trip_service.models.Trip;
import pt.ipcb.ad.trip_service.models.TripStatus;

import java.util.List;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    // 1. Encontrar viagens por estado
    List<Trip> findByStatus(TripStatus status);

    // 2. Pesquisar APENAS por destino (o que tinhas antes)
    List<Trip> findByEndLocationNameContainingIgnoreCase(String destination);

    // 3. --- O MÉTODO QUE FALTAVA ---
    // Pesquisa por destino E garante que o estado é o que pedimos (ex: ABERTO)
    List<Trip> findByEndLocationNameContainingIgnoreCaseAndStatus(String destination, TripStatus status);

    // 4. Encontrar viagens de um condutor
    List<Trip> findByDriverId(Long driverId);
}