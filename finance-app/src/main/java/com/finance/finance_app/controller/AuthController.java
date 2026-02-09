package com.finance.finance_app.controller;

import com.finance.finance_app.dto.AuthRequest;
import com.finance.finance_app.dto.AuthResponse;
import com.finance.finance_app.security.JwtUtil;
import com.finance.finance_app.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        var auth = new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword());
        authManager.authenticate(auth);
        String token = jwtUtil.generateToken(request.getUsername());
        return new AuthResponse(token);
    }

    @PostMapping("/register")
    public void register(@Valid @RequestBody AuthRequest request) {
        userService.register(request.getUsername(), request.getPassword(), "USER");
    }
}
