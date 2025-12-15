package com.finbankx.controller.web;

import com.finbankx.dto.AuthResponse;
import com.finbankx.dto.LoginRequest;
import com.finbankx.dto.RegisterRequest;
import com.finbankx.model.Role;
import com.finbankx.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/web")
public class WebAuthController {
    
    private final AuthService authService;
    
    public WebAuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "auth/login";
    }
    
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute LoginRequest loginRequest,
                       BindingResult result,
                       HttpServletResponse response,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "auth/login";
        }
        
        try {
            AuthResponse authResponse = authService.login(loginRequest);
            
            // Store JWT token in cookie for frontend
            Cookie tokenCookie = new Cookie("JWT_TOKEN", authResponse.getToken());
            tokenCookie.setHttpOnly(true);
            tokenCookie.setSecure(false); // Set to true in production with HTTPS
            tokenCookie.setPath("/");
            tokenCookie.setMaxAge(3600); // 1 hour
            response.addCookie(tokenCookie);
            
            redirectAttributes.addFlashAttribute("success", "Login successful!");
            return "redirect:/web/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Invalid email or password");
            return "redirect:/web/login";
        }
    }
    
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        model.addAttribute("roles", Role.values());
        return "auth/register";
    }
    
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest registerRequest,
                          BindingResult result,
                          HttpServletResponse response,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("roles", Role.values());
            return "auth/register";
        }
        
        try {
            AuthResponse authResponse = authService.register(registerRequest);
            
            // Store JWT token in cookie
            Cookie tokenCookie = new Cookie("JWT_TOKEN", authResponse.getToken());
            tokenCookie.setHttpOnly(true);
            tokenCookie.setSecure(false);
            tokenCookie.setPath("/");
            tokenCookie.setMaxAge(3600);
            response.addCookie(tokenCookie);
            
            redirectAttributes.addFlashAttribute("success", "Registration successful!");
            return "redirect:/web/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/web/register";
        }
    }
    
    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        // Clear JWT token cookie
        Cookie tokenCookie = new Cookie("JWT_TOKEN", "");
        tokenCookie.setHttpOnly(true);
        tokenCookie.setPath("/");
        tokenCookie.setMaxAge(0);
        response.addCookie(tokenCookie);
        return "redirect:/web/login";
    }
}

