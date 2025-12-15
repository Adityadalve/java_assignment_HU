package com.finbankx.service;

import com.finbankx.dto.RegisterRequest;
import com.finbankx.exception.UserAlreadyExistsException;
import com.finbankx.model.Role;
import com.finbankx.model.User;
import com.finbankx.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private UserService userService;
    
    private RegisterRequest registerRequest;
    
    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("Test123!@#");
        registerRequest.setRole(Role.CUSTOMER);
        registerRequest.setFirstName("John");
        registerRequest.setLastName("Doe");
        registerRequest.setPhone("1234567890");
    }
    
    @Test
    void testRegister_Success() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });
        
        User result = userService.register(registerRequest);
        
        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        assertEquals("encoded-password", result.getPasswordHash());
        assertEquals(Role.CUSTOMER, result.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }
    
    @Test
    void testRegister_EmailAlreadyExists() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        
        assertThrows(UserAlreadyExistsException.class, () -> {
            userService.register(registerRequest);
        });
        
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    void testFindByEmail_Success() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        
        User result = userService.findByEmail("test@example.com");
        
        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
    }
    
    @Test
    void testFindByEmail_NotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        
        assertThrows(RuntimeException.class, () -> {
            userService.findByEmail("test@example.com");
        });
    }
}




