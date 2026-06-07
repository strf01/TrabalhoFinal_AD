package pt.ipcb.ad.trip_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ipcb.ad.trip_service.models.Booking;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    // Encontrar todas as reservas de um utilizador
    List<Booking> findByPassengerId(Long passengerId);

    // Encontrar reserva específica para cancelamento
    Optional<Booking> findByTripIdAndPassengerId(Long tripId, Long passengerId);
}