package com.example.videoRental.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.videoRental.dto.LoginResponse;
import com.example.videoRental.dto.RegisterRequest;
import com.example.videoRental.entity.Role;
import com.example.videoRental.entity.User;
import com.example.videoRental.repository.UserRepository;
import com.example.videoRental.security.JwtUtil;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered");
        }
        Role role = req.getRole() == null ? Role.CUSTOMER : req.getRole();
        String hashed = passwordEncoder.encode(req.getPassword());
        User user = new User(req.getEmail(), hashed, req.getFirstName(), req.getLastName(), role);
        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    
    @GetMapping("/login")
    public ResponseEntity<LoginResponse> login(Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(new LoginResponse(
                user.getId(), 
                user.getEmail(), 
                user.getFirstName(), 
                user.getLastName(), 
                user.getRole().name()
        ));
    }
}
