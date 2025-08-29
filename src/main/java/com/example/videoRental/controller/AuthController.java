package com.example.videoRental.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.videoRental.dto.LoginResponse;
import com.example.videoRental.dto.RegisterRequest;
import com.example.videoRental.entity.Role;
import com.example.videoRental.entity.User;
import com.example.videoRental.repository.UserRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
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

    /**
    * Basic Auth login probe. If credentials are valid (via Basic Auth), Spring injects Authentication.
    * Without Authorization header or invalid creds, Spring returns 401 automatically.
    */
    @GetMapping("/login")
    public ResponseEntity<LoginResponse> login(Authentication authentication) {
    // At this point, user is authenticated
    User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
    return ResponseEntity.ok(new LoginResponse(
    user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole().name()
    ));
    }
}
