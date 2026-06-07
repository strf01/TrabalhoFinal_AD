package pt.ipcb.ad.trip_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.ipcb.ad.trip_service.models.Rental;
import pt.ipcb.ad.trip_service.models.TripStatus; // Importa o Enum
import java.util.Optional;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    // Agora aceita TripStatus em vez de String
    Optional<Rental> findByUserIdAndStatus(Long userId, TripStatus status);
}