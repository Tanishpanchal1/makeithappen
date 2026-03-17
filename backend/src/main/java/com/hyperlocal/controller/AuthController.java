package com.hyperlocal.controller;

import com.hyperlocal.dto.LoginRequest;
import com.hyperlocal.dto.LoginResponse;
import com.hyperlocal.entity.User;
import com.hyperlocal.repository.UserRepository;
import com.hyperlocal.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Error: User is not found."));

        String jwt = jwtUtils.generateTokenFromEmail(user.getEmail(), user.getRole().name());

        return ResponseEntity.ok(new LoginResponse(
                jwt,
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole()));
    }
}
