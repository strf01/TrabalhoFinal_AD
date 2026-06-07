package pt.ipcb.ad.auth_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ipcb.ad.auth_service.dtos.UserUpdateDTO;
import pt.ipcb.ad.auth_service.models.User;
import pt.ipcb.ad.auth_service.services.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService service;


    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        return new ResponseEntity<>(service.createUser(user), HttpStatus.CREATED);
    }

    @GetMapping
    public List<User> getAll() {
        return service.getAllUsers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getUserById(id));
    }

    @GetMapping("/{id}/name")
    public ResponseEntity<String> getUserName(@PathVariable Long id) {
        return ResponseEntity.ok(service.getUserById(id).getName());
    }

    @GetMapping("/search")
    public ResponseEntity<User> getByUsername(@RequestParam String username) {
        return ResponseEntity.ok(service.getUserByUsername(username));
    }

    @PostMapping("/{userId}/vehicles/{matricula}")
    public ResponseEntity<User> addVehicle(@PathVariable Long userId, @PathVariable String matricula) {
        return ResponseEntity.ok(service.addVehicleToUser(userId, matricula));
    }

    @PostMapping("/{userId}/saldo")
    public ResponseEntity<User> updateBalance(@PathVariable Long userId, @RequestParam Double valor) {
        // Chama o método que acabámos de corrigir
        return ResponseEntity.ok(service.updateBalance(userId, valor));
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(
            @PathVariable Long id,
            @RequestBody UserUpdateDTO dto) {

        return ResponseEntity.ok(
                service.updateUser(id, dto.getName(), dto.getPreferences())
        );
    }

    @PatchMapping("/{id}/preferences")
    public ResponseEntity<User> addPreference(@PathVariable Long id, @RequestParam String preference) {
        return ResponseEntity.ok(service.addPreferenceToUser(id, preference));
    }

    @DeleteMapping("/{id}/preferences")
    public ResponseEntity<User> removePreference(@PathVariable Long id, @RequestParam String preference) {
        return ResponseEntity.ok(service.removePreferenceFromUser(id, preference));
    }

    @PatchMapping("/{id}/roles")
    public ResponseEntity<User> addRole(@PathVariable Long id, @RequestParam String role) {
        return ResponseEntity.ok(service.addRoleToUser(id, role));
    }

    @DeleteMapping("/{id}/roles")
    public ResponseEntity<User> removeRole(@PathVariable Long id, @RequestParam String role) {
        return ResponseEntity.ok(service.removeRoleFromUser(id, role));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<Void> updatePassword(
            @PathVariable Long id,
            @RequestBody pt.ipcb.ad.auth_service.dtos.UserPasswordDTO dto) {

        service.updatePassword(id, dto.getCurrentPassword(), dto.getNewPassword());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<User> login(@RequestBody pt.ipcb.ad.auth_service.dtos.UserLoginDTO loginDto) {
        return ResponseEntity.ok(service.login(loginDto.getUsername(), loginDto.getPassword()));
    }

    @PatchMapping("/{id}/block")
    public ResponseEntity<User> blockUser(@PathVariable Long id, @RequestParam Boolean blocked) {
        return ResponseEntity.ok(service.toggleBlock(id, blocked));
    }
}
