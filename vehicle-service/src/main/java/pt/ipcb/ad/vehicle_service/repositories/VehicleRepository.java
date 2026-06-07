package pt.ipcb.ad.vehicle_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ipcb.ad.vehicle_service.models.Vehicle;
import pt.ipcb.ad.vehicle_service.models.VehicleStatus;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    List<Vehicle> findByEstado(VehicleStatus estado);
}
