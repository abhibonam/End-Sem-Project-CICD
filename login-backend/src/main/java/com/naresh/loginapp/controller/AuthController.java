package com.naresh.loginapp.controller;

import com.naresh.loginapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5174")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    // ---------------- Signup ----------------
    @PostMapping("/signup")
    @Transactional
    public ResponseEntity<Map<String, String>> signup(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");
        String username = request.get("username");
        String batch = request.get("batch");

        if(batch.equals("admin")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "error", "message", "Cannot signup as admin"));
        }

        if(userExists(email, batch)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "error", "message", "User with this email already exists"));
        }

        createBatchTableIfNotExist(batch);

        String insertQuery = "INSERT INTO " + batch + " (email, password, username) VALUES (?, ?, ?)";
        userRepository.executeUpdate(insertQuery, email, password, username);

        return ResponseEntity.ok(Map.of("status", "success", "message", "Registered successfully"));
    }

    // ---------------- Login ----------------
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");
        String batch = request.get("batch");

        // Admin login
        if(batch.equals("admin")) {
            String empCode = request.get("empCode");
            String query = "SELECT * FROM admin WHERE email=? AND password=? AND emp_code=?";
            List<Map<String,Object>> admins = userRepository.executeSelect(query, email, password, empCode);

            if(admins.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", "error", "message", "Invalid admin credentials or code"));
            }
            return ResponseEntity.ok(Map.of("status", "success", "message", "Login successful"));
        }

        // Regular batch login
        if(!userTableExists(batch)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("status", "error", "message", "Batch does not exist"));
        }

        String checkQuery = "SELECT * FROM " + batch + " WHERE email=? AND password=?";
        List<Map<String,Object>> users = userRepository.executeSelect(checkQuery, email, password);
        if(users.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("status", "error", "message", "Invalid credentials for selected batch"));
        }

        return ResponseEntity.ok(Map.of("status", "success", "message", "Login successful"));
    }

    // ---------------- Helper Methods ----------------
    private boolean userExists(String email, String batch) {
        if(!userTableExists(batch)) return false;
        String query = "SELECT * FROM " + batch + " WHERE email=?";
        List<Map<String,Object>> users = userRepository.executeSelect(query, email);
        return !users.isEmpty();
    }

    private boolean userTableExists(String batch) {
        String query = "SHOW TABLES LIKE '" + batch + "'";
        List<Map<String,Object>> tables = userRepository.executeSelect(query);
        return !tables.isEmpty();
    }

    private void createBatchTableIfNotExist(String batch) {
        if(!userTableExists(batch)) {
            String query = "CREATE TABLE " + batch + " (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT," +
                    "email VARCHAR(255) UNIQUE," +
                    "password VARCHAR(255)," +
                    "username VARCHAR(255)" +
                    ")";
            userRepository.executeUpdate(query);
        }
    }
}
