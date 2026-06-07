package pt.ipcb.ad.auth_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ipcb.ad.auth_service.models.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Método para login (encontrar por username)
    Optional<User> findByUsername(String username);

    // Verifica se já existe (para evitar duplicados no registo)
    boolean existsByUsername(String username);
}
