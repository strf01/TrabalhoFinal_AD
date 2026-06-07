package pt.ipcb.ad.auth_service.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pt.ipcb.ad.auth_service.models.User;
import pt.ipcb.ad.auth_service.models.UserPreferences;
import pt.ipcb.ad.auth_service.repositories.UserRepository;
import pt.ipcb.ad.auth_service.models.UserTypes;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;

    // Injetado pelo Spring (bean definido em SecurityConfig)
    private final PasswordEncoder passwordEncoder;

    public User createUser(User user) {
        if (repository.existsByUsername(user.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Username já existe.");
        }

        String passwordCodificada = passwordEncoder.encode(user.getPassword());
        user.setPassword(passwordCodificada);

        return repository.save(user);
    }

    public List<User> getAllUsers() {
        return repository.findAll();
    }

    public User getUserById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilizador não encontrado"));
    }

    public User getUserByUsername(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilizador não encontrado"));
    }

    @Transactional
    public User addVehicleToUser(Long userId, String matricula) {
        User user = getUserById(userId);
        user.addVehicle(matricula);
        return repository.save(user);
    }

    @Transactional
    public User updateBalance(Long userId, double valor) {

        User user = getUserById(userId);

        // Opcional: Impedir que o saldo fique negativo (dívida)
        if (user.getBalance() + valor < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Saldo insuficiente.");
        }

        user.addBalance(valor);
        return repository.save(user);
    }

    @Transactional
    public User updateUser(Long id, String newName, Set<UserPreferences> newPreferences) {
        User user = getUserById(id); // Já lança erro 404 se não existir

        // Só atualiza se o valor não for nulo
        if (newName != null && !newName.isBlank()) {
            user.setName(newName);
        }

        if (newPreferences != null) {
            // Limpa as antigas e define as novas (comportamento de 'Save')
            user.getPreferences().clear();
            user.getPreferences().addAll(newPreferences);
        }

        return repository.save(user);
    }

    @Transactional
    public User addPreferenceToUser(Long id, String preferenceName) {
        User user = getUserById(id);
        try {
            UserPreferences pref = UserPreferences.valueOf(preferenceName.toUpperCase());
            user.getPreferences().add(pref); // Set evita duplicados automaticamente
            return repository.save(user);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preferência inválida: " + preferenceName);
        }
    }

    @Transactional
    public User removePreferenceFromUser(Long id, String preferenceName) {
        User user = getUserById(id);
        try {
            UserPreferences pref = UserPreferences.valueOf(preferenceName.toUpperCase());
            user.getPreferences().remove(pref);
            return repository.save(user);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preferência inválida");
        }
    }

    @Transactional
    public User addRoleToUser(Long id, String roleName) {
        User user = getUserById(id);
        try {

            UserTypes role = UserTypes.valueOf(roleName.toUpperCase());
            user.getRole().add(role);
            return repository.save(user);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role inválida: " + roleName);
        }
    }

    @Transactional
    public User removeRoleFromUser(Long id, String roleName) {
        User user = getUserById(id);
        try {
            UserTypes role = UserTypes.valueOf(roleName.toUpperCase());

            // Segurança: Impedir que o user fique sem nenhuma role
            if (user.getRole().size() <= 1 && user.getRole().contains(role)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O utilizador deve ter pelo menos uma role.");
            }

            user.getRole().remove(role);
            return repository.save(user);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role inválida");
        }
    }

    @Transactional
    public void updatePassword(Long id, String currentPassword, String newPassword) {
        User user = getUserById(id);

        // Verifica se a password atual enviada bate certo com a da BD (encriptada)
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password atual incorreta.");
        }

        // Encripta a nova password e guarda
        user.setPassword(passwordEncoder.encode(newPassword));
        repository.save(user);
    }

    public User login(String username, String password) {
        User user = repository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        // --- VERIFICAÇÃO DE BLOQUEIO (NOVO) ---
        if (Boolean.TRUE.equals(user.getIsBlocked())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Conta bloqueada. Contacte o suporte.");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        return user;
    }

    @Transactional
    public User toggleBlock(Long id, Boolean blockStatus) {
        User user = getUserById(id);
        user.setIsBlocked(blockStatus);
        return repository.save(user);
    }
}
