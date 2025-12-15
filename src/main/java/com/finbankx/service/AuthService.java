package com.finbankx.service;

import com.finbankx.dto.AuthResponse;
import com.finbankx.dto.LoginRequest;
import com.finbankx.dto.RegisterRequest;
import com.finbankx.exception.InvalidCredentialsException;
import com.finbankx.model.Role;
import com.finbankx.model.User;
import com.finbankx.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

@Service
public class AuthService {
    
    private final UserService userService;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;
    
    public AuthService(UserService userService, 
                      JwtTokenProvider tokenProvider,
                      PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        User user = userService.register(request);
        
        String token = tokenProvider.generateToken(
            user.getId(), 
            Collections.singletonList(user.getRole())
        );
        
        return new AuthResponse(token, "Bearer", user.getId(), user.getEmail(), user.getRole().name());
    }
    
    public AuthResponse login(LoginRequest request) {
        User user = userService.findByEmail(request.getEmail());
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        
        String token = tokenProvider.generateToken(
            user.getId(), 
            Collections.singletonList(user.getRole())
        );
        
        return new AuthResponse(token, "Bearer", user.getId(), user.getEmail(), user.getRole().name());
    }
}


