package com.finbankx.security;

import com.finbankx.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {
    
    private JwtTokenProvider tokenProvider;
    private static final String SECRET = "test-secret-key-minimum-32-characters-long-for-hmac-sha";
    private static final long EXPIRATION_MS = 3600000; // 1 hour
    
    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider(SECRET, EXPIRATION_MS);
    }
    
    @Test
    void testGenerateToken() {
        Long userId = 1L;
        List<Role> roles = Collections.singletonList(Role.CUSTOMER);
        
        String token = tokenProvider.generateToken(userId, roles);
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }
    
    @Test
    void testValidateToken_Valid() {
        Long userId = 1L;
        List<Role> roles = Collections.singletonList(Role.CUSTOMER);
        
        String token = tokenProvider.generateToken(userId, roles);
        boolean isValid = tokenProvider.validateToken(token);
        
        assertTrue(isValid);
    }
    
    @Test
    void testValidateToken_Invalid() {
        String invalidToken = "invalid.token.here";
        boolean isValid = tokenProvider.validateToken(invalidToken);
        
        assertFalse(isValid);
    }
    
    @Test
    void testGetUserIdFromToken() {
        Long userId = 1L;
        List<Role> roles = Collections.singletonList(Role.CUSTOMER);
        
        String token = tokenProvider.generateToken(userId, roles);
        Long extractedUserId = tokenProvider.getUserIdFromToken(token);
        
        assertEquals(userId, extractedUserId);
    }
    
    @Test
    void testGetRolesFromToken() {
        Long userId = 1L;
        List<Role> roles = Collections.singletonList(Role.ADMIN);
        
        String token = tokenProvider.generateToken(userId, roles);
        List<Role> extractedRoles = tokenProvider.getRolesFromToken(token);
        
        assertNotNull(extractedRoles);
        assertEquals(1, extractedRoles.size());
        assertEquals(Role.ADMIN, extractedRoles.get(0));
    }
}




