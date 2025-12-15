package com.finbankx.controller.web;

import com.finbankx.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/web")
public class WebDashboardController {
    
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        if (principal != null) {
            model.addAttribute("user", principal);
            model.addAttribute("userRole", principal.getRole().name());
        }
        return "dashboard";
    }
    
    @GetMapping("/")
    public String home() {
        return "redirect:/web/dashboard";
    }
}

