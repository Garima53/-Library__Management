package com.library.inventory.controller;

import com.library.inventory.dto.AuthResponse;
import com.library.inventory.dto.LoginRequest;
import com.library.inventory.dto.RegisterRequest;
import com.library.inventory.model.Role;
import com.library.inventory.model.User;
import com.library.inventory.security.JwtUtil;
import com.library.inventory.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                           UserDetailsService userDetailsService,
                           UserService userService,
                           JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public User register(@Valid @RequestBody RegisterRequest request) {
        // For simplicity, anyone who registers becomes ADMIN.
        // In a real app, you'd default to VIEWER and have an existing ADMIN promote users.
        return userService.registerUser(request.getUsername(), request.getPassword(), Role.ADMIN);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
        String token = jwtUtil.generateToken(userDetails);

        String role = userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");

        return new AuthResponse(token, userDetails.getUsername(), role);
    }
}