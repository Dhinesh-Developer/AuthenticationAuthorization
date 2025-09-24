package com.arise.controller;

import com.arise.Repository.UserRepository;
import com.arise.Service.CustomUserDetailsService;
import com.arise.config.JwtProvider;
import com.arise.model.Users;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtProvider jwtProvider;

    // ------------------- Signup -------------------
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Users user) {

        // Validate required fields
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Email cannot be empty!");
        }

        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Password cannot be empty!");
        }

        if (userRepository.findByEmail(user.getEmail()) != null) {
            return ResponseEntity.badRequest().body("Email is already used!");
        }

        // Encode password and set default role
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        Users savedUser = userRepository.save(user);

        // Authenticate manually (JWT generation)
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                savedUser.getEmail(), null
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtProvider.generateToken(authentication);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User registered successfully!");
        response.put("jwt", jwt);
        response.put("role", savedUser.getRole());

        return ResponseEntity.ok(response);
    }

    // ------------------- Signin -------------------
    @PostMapping("/signin")
    public ResponseEntity<?> signin(@RequestBody Users user) {
        Users existingUser = userRepository.findByEmail(user.getEmail());

        if (existingUser == null || !passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                existingUser.getEmail(),
                null,
                customUserDetailsService.loadUserByUsername(existingUser.getEmail()).getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = jwtProvider.generateToken(authentication);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful!");
        response.put("jwt", jwt);
        response.put("role", existingUser.getRole());

        return ResponseEntity.ok(response);
    }
}
