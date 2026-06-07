package pt.ipcb.ad.trip_service.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pt.ipcb.ad.trip_service.clients.AuthClient;
import pt.ipcb.ad.trip_service.clients.PaymentClient;
import pt.ipcb.ad.trip_service.clients.VehicleClient;
import pt.ipcb.ad.trip_service.dtos.UserBalanceDTO;
import pt.ipcb.ad.trip_service.dtos.VehicleDTO;
import pt.ipcb.ad.trip_service.models.Booking;
import pt.ipcb.ad.trip_service.models.Trip;
import pt.ipcb.ad.trip_service.models.TripStatus;
import pt.ipcb.ad.trip_service.repositories.BookingRepository;
import pt.ipcb.ad.trip_service.repositories.TripRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TripService {

    private static final Logger log = LoggerFactory.getLogger(TripService.class);

    private final TripRepository tripRepository;
    private final BookingRepository bookingRepository;
    private final VehicleClient vehicleClient;
    private final AuthClient authClient;
    private final PaymentClient paymentClient;

    // --- CRIAR VIAGEM ---
    public Trip createTrip(Trip trip) {
        // 1. Validar Veículo
        VehicleDTO vehicle;
        try {
            vehicle = vehicleClient.getVehicle(trip.getVehicleId());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veículo não encontrado ou serviço indisponível.");
        }

        // 2. Validação de estado
        if (!"INATIVO".equalsIgnoreCase(vehicle.estado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O veículo deve estar na garagem (INATIVO) para iniciar uma viagem.");
        }

        // 3. Validação de lugares
        int maxLugaresPermitidos = vehicle.lugares() - 1;
        if (trip.getAvailableSeats() > maxLugaresPermitidos) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O veículo só permite " + maxLugaresPermitidos + " passageiros.");
        }

        // 4. Bloquear o carro
        vehicleClient.updateStatus(trip.getVehicleId(), "EM_USO");

        trip.setStatus(TripStatus.ABERTO);
        return tripRepository.save(trip);
    } // Fim do createTrip

    // --- LISTAR PASSAGEIROS ---
    public List<String> getTripPassengers(Long tripId) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viagem não encontrada"));

        return trip.getBookings().stream()
                .map(booking -> authClient.getUserName(booking.getPassengerId()))
                .collect(Collectors.toList());
    }

    // --- RESERVAR VIAGEM ---
    @Transactional
    public Booking createBooking(Long tripId, Booking booking) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viagem não encontrada"));

        if (trip.getStatus() != TripStatus.ABERTO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esta viagem já não aceita passageiros.");
        }
        if (trip.getAvailableSeats() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Viagem cheia!");
        }
        if (trip.getDriverId().equals(booking.getPassengerId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O condutor não pode reservar lugar na própria viagem.");
        }

        boolean jaReservou = trip.getBookings().stream()
                .anyMatch(b -> b.getPassengerId().equals(booking.getPassengerId()));
        if (jaReservou) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Já tens lugar reservado nesta viagem!");
        }

        UserBalanceDTO userBalance = authClient.getUserBalance(booking.getPassengerId());
        if (userBalance.balance() < trip.getPricePerSeat()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Saldo insuficiente.");
        }

        try {
            paymentClient.makePayment(new PaymentClient.TransactionRequest(
                    trip.getId(),
                    booking.getPassengerId(),
                    trip.getDriverId(),
                    trip.getPricePerSeat()
            ));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha no pagamento: " + e.getMessage());
        }

        trip.setAvailableSeats(trip.getAvailableSeats() - 1);
        tripRepository.save(trip);

        booking.setTrip(trip);
        booking.setPrice(trip.getPricePerSeat());
        return bookingRepository.save(booking);
    }

    // --- MÉTODOS AUXILIARES ---
    public List<Trip> getOpenTrips() {
        return tripRepository.findByStatus(TripStatus.ABERTO);
    }

    public List<Trip> searchTripsByDestination(String destination) {
        return tripRepository.findByEndLocationNameContainingIgnoreCaseAndStatus(destination, TripStatus.ABERTO);
    }

    public Trip getTripById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Viagem não encontrada"));
    }

    public Trip updateTripStatus(Long id, TripStatus status) {
        Trip trip = getTripById(id);
        trip.setStatus(status);
        return tripRepository.save(trip);
    }

    public List<Trip> getTripsBookedByUser(Long userId) {
        List<Booking> bookings = bookingRepository.findByPassengerId(userId);
        return bookings.stream().map(Booking::getTrip).toList();
    }

    @Transactional
    public void cancelBooking(Long tripId, Long passengerId) {
        Booking booking = bookingRepository.findByTripIdAndPassengerId(tripId, passengerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva não encontrada."));

        Trip trip = booking.getTrip();

        // --- NOVO: PROCESSAR REEMBOLSO ---
        try {
            // Condutor (Payer) devolve a Passageiro (Payee)
            paymentClient.makeRefund(new PaymentClient.TransactionRequest(
                    trip.getId(),
                    trip.getDriverId(),      // Payer: Condutor
                    booking.getPassengerId(),// Payee: Passageiro
                    booking.getPrice()       // Valor a devolver
            ));
        } catch (Exception e) {
            // Se o reembolso falhar (ex: condutor já gastou o dinheiro), podes decidir:
            // 1. Lançar erro e impedir cancelamento
            // 2. Apenas logar o erro e cancelar na mesma (o passageiro perde o dinheiro)
            log.error("Erro no reembolso da reserva (trip={}, passageiro={}): {}", tripId, passengerId, e.getMessage());
            // throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erro ao processar reembolso.");
        }
        // ---------------------------------

        trip.setAvailableSeats(trip.getAvailableSeats() + 1);
        tripRepository.save(trip);
        bookingRepository.delete(booking);
    }
}