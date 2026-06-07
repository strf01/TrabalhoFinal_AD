package pt.ipcb.ad.vehicle_service.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pt.ipcb.ad.vehicle_service.models.Vehicle;
import pt.ipcb.ad.vehicle_service.models.VehicleStatus;
import pt.ipcb.ad.vehicle_service.repositories.VehicleRepository;

import java.util.List;

@Service
@RequiredArgsConstructor

public class VehicleService {

    private final VehicleRepository repository;

    public Vehicle createVehicle (Vehicle vehicle){
        if (repository.existsById(vehicle.getMatricula())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Matrícula já existe!"
            );
        }

        vehicle.setEstado(VehicleStatus.INATIVO);
        return repository.save(vehicle);
    }

    public List<Vehicle> getAllVehicles() {
        return repository.findAll();
    }

    public Vehicle getVehicleByMatricula(String matricula) {
        return repository.findById(matricula)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Veículo não encontrado: " + matricula
                ));

    }

    public List<Vehicle> getAvailableVehicles() {
        return repository.findByEstado(VehicleStatus.DISPONIVEL);
    }

    public void deleteVehicle(String matricula) {
        if (!repository.existsById(matricula)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Veículo não encontrado para remover."
            );
        }
        repository.deleteById(matricula);
    }
    public Vehicle updateVehicle(Vehicle vehicle) {
        // O save do repositório serve para Criar E Atualizar.
        // Como não fazemos verificação "if exists", ele atualiza o existente.
        return repository.save(vehicle);
    }

    public Vehicle updateVehiclePrice(String matricula, Double novoPreco) {
        Vehicle vehicle = repository.findById(matricula)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado: " + matricula));

        if (novoPreco < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O preço não pode ser negativo.");
        }

        // 3. Atualiza o valor
        vehicle.setPreco(novoPreco);

        // 4. Guarda na base de dados e devolve o carro atualizado
        return repository.save(vehicle);
    }
}
