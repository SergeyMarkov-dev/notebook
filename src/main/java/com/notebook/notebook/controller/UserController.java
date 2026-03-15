package com.notebook.notebook.controller;

import com.notebook.notebook.model.User;
import com.notebook.notebook.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserRepository userRepository;

    @GetMapping
    public List<User> getAllUsers() {
        log.info("API CALL: Fetching all users from database...");
        List<User> users = userRepository.findAll();
        log.info("API CALL: Found {} users returning to client.", users.size());
        return users;
    }

    @PostMapping
    public ResponseEntity<String> createUser(@RequestParam("username") String username,
            @RequestParam("email") String email) {
        log.info("API CALL: Creating new user: username={}, email={}", username, email);
        if (userRepository.findByUsername(username).isPresent()) {
            log.warn("API CALL: User creation failed, username {} already exists", username);
            return ResponseEntity.badRequest().body("Пользователь с таким именем (username) уже существует!");
        }

        try {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            User savedUser = userRepository.save(user);
            log.info("API CALL: User created successfully with ID {}", savedUser.getId());
            return ResponseEntity.ok("User created successfully");
        } catch (DataIntegrityViolationException e) {
            log.error("API CALL: Failed to create user due to integrity constraint", e);
            if (e.getMessage() != null && e.getMessage().contains("email")) {
                return ResponseEntity.badRequest().body("Пользователь с таким Email уже существует!");
            }
            return ResponseEntity.badRequest()
                    .body("Ошибка базы данных (нарушение уникальности). Выберите другие данные.");
        } catch (Exception e) {
            log.error("API CALL: Failed to create user", e);
            return ResponseEntity.internalServerError().body("Внутренняя ошибка сервера: " + e.getMessage());
        }
    }
}
