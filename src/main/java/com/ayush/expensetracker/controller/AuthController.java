package com.ayush.expensetracker.controller;

import com.ayush.expensetracker.dto.AuthResponse;
import com.ayush.expensetracker.dto.LoginRequest;
import com.ayush.expensetracker.dto.RegisterRequest;
import com.ayush.expensetracker.entity.Role;
import com.ayush.expensetracker.entity.User;
import com.ayush.expensetracker.repository.UserRepository;
import com.ayush.expensetracker.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;

    public AuthController(UserRepository users, PasswordEncoder encoder,
                          AuthenticationManager authManager, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.authManager = authManager; this.jwt = jwt;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest r) {
        if (users.existsByEmail(r.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        User u = users.save(new User(r.name(), r.email(), encoder.encode(r.password()), Role.USER));
        return new AuthResponse(jwt.generateToken(u), u.getName(), u.getEmail(), u.getRole().name());
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(r.email(), r.password()));
        User u = users.findByEmail(r.email()).orElseThrow();
        return new AuthResponse(jwt.generateToken(u), u.getName(), u.getEmail(), u.getRole().name());
    }
}
