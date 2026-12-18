package com.reservation.controller;

import com.reservation.DBConnection;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.sql.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    @PostMapping("/signup")
    public Map<String,Object> signup(@RequestBody Map<String,String> body) {
        String username = body.getOrDefault("username", "").trim().toLowerCase();
        String password = body.getOrDefault("password", "");
        if (username.length() < 3 || password.length() < 6)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a username/email (min 3 characters) and password (min 6 characters).");
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement("INSERT INTO users(username,password_hash) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, username); p.setString(2, DBConnection.hashPassword(password)); p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) { if (r.next()) return Map.of("id", r.getInt(1), "username", username, "message", "Account created successfully"); }
            try (PreparedStatement q = c.prepareStatement("SELECT id FROM users WHERE username=?")) { q.setString(1, username); try (ResultSet r=q.executeQuery()) { if(r.next()) return Map.of("id",r.getInt(1),"username",username,"message","Account created successfully"); } }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create account");
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("unique")) throw new ResponseStatusException(HttpStatus.CONFLICT, "This username/email is already registered.");
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Signup failed: " + e.getMessage());
        }
    }
    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody Map<String,String> body) {
        String username = body.getOrDefault("username", "").trim().toLowerCase();
        String hash = DBConnection.hashPassword(body.getOrDefault("password", ""));
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,username FROM users WHERE username=? AND password_hash=?")) {
            p.setString(1, username); p.setString(2, hash);
            try (ResultSet r = p.executeQuery()) { if (r.next()) return Map.of("id", r.getInt("id"), "username", r.getString("username"), "message", "Login successful"); }
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username/email or password.");
        } catch (SQLException e) { throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Login failed: " + e.getMessage()); }
    }
}
