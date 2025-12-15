package com.finbankx.controller.web;

import com.finbankx.controller.RegexSearchController;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/web/search")
@PreAuthorize("hasAnyRole('ADMIN','OPS')")
public class WebSearchController {
    
    private final RegexSearchController regexSearchController;
    
    public WebSearchController(RegexSearchController regexSearchController) {
        this.regexSearchController = regexSearchController;
    }
    
    @GetMapping
    public String searchForm(Model model) {
        model.addAttribute("pattern", "");
        model.addAttribute("scope", "all");
        model.addAttribute("results", List.<String>of());
        return "search/regex";
    }
    
    @PostMapping
    public String search(@RequestParam String pattern,
                        @RequestParam(required = false, defaultValue = "all") String scope,
                        Model model) {
        try {
            ResponseEntity<List<String>> response = regexSearchController.regexSearch(pattern, scope);
            model.addAttribute("results", response.getBody());
            model.addAttribute("error", null);
        } catch (Exception e) {
            model.addAttribute("results", List.<String>of());
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("pattern", pattern);
        model.addAttribute("scope", scope);
        return "search/regex";
    }
}

