package com.finbankx.controller.web;

import com.finbankx.dto.UserImportResult;
import com.finbankx.service.UserImportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/web/users/import")
@PreAuthorize("hasRole('ADMIN')")
public class WebUserImportController {
    
    private final UserImportService userImportService;
    
    public WebUserImportController(UserImportService userImportService) {
        this.userImportService = userImportService;
    }
    
    @GetMapping
    public String importForm(Model model) {
        return "users/import";
    }
    
    @PostMapping
    public String importUsers(@RequestParam("file") MultipartFile file,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a file to upload.");
            return "redirect:/web/users/import";
        }
        
        try {
            UserImportResult result = userImportService.importUsers(file);
            model.addAttribute("importResult", result);
            return "users/import-result";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Import failed: " + e.getMessage());
            return "redirect:/web/users/import";
        }
    }
}

