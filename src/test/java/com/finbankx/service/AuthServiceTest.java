package com.finbankx.service;

import com.finbankx.dto.AuthResponse;
import com.finbankx.dto.LoginRequest;
import com.finbankx.dto.RegisterRequest;
import com.finbankx.exception.InvalidCredentialsException;
import com.finbankx.model.Role;
import com.finbankx.model.User;
import com.finbankx.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    
    @Mock
    private UserService userService;
    
    @Mock
    private JwtTokenProvider tokenProvider;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private AuthService authService;
    
    private User testUser;
    
    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setPasswordHash("encoded-password");
        testUser.setRole(Role.CUSTOMER);
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
    }
    
    @Test
    void testRegister_Success() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        request.setPassword("Test123!@#");
        request.setRole(Role.CUSTOMER);
        request.setFirstName("John");
        request.setLastName("Doe");
        
        when(userService.register(any(RegisterRequest.class))).thenReturn(testUser);
        when(tokenProvider.generateToken(anyLong(), anyList())).thenReturn("test-token");
        
        AuthResponse response = authService.register(request);
        
        assertNotNull(response);
        assertEquals("test-token", response.getToken());
        assertEquals(1L, response.getUserId());
        verify(userService, times(1)).register(any(RegisterRequest.class));
        verify(tokenProvider, times(1)).generateToken(anyLong(), anyList());
    }
    
    @Test
    void testLogin_Success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("Test123!@#");
        
        when(userService.findByEmail(anyString())).thenReturn(testUser);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(tokenProvider.generateToken(anyLong(), anyList())).thenReturn("test-token");
        
        AuthResponse response = authService.login(request);
        
        assertNotNull(response);
        assertEquals("test-token", response.getToken());
        assertEquals(1L, response.getUserId());
        verify(passwordEncoder, times(1)).matches(anyString(), anyString());
    }
    
    @Test
    void testLogin_InvalidPassword() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("WrongPassword");
        
        when(userService.findByEmail(anyString())).thenReturn(testUser);
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
        
        assertThrows(InvalidCredentialsException.class, () -> {
            authService.login(request);
        });
        
        verify(tokenProvider, never()).generateToken(anyLong(), anyList());
    }
}




