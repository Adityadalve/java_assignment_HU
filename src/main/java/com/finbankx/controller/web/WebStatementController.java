package com.finbankx.controller.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/web/statements")
public class WebStatementController {
    
    @GetMapping
    public String statements(
            @RequestParam(required = false) String month,
            @AuthenticationPrincipal com.finbankx.security.UserPrincipal principal,
            Model model) {
        
        if (month == null) {
            month = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        }
        
        model.addAttribute("selectedMonth", month);
        model.addAttribute("accounts", java.util.Collections.emptyList()); // TODO: load user accounts
        
        return "statements/list";
    }
    
    @GetMapping("/download/csv")
    public String downloadCsv(@RequestParam String month,
                             @RequestParam Long accountId) {
        // TODO: implement CSV download
        return "redirect:/web/statements";
    }
    
    @GetMapping("/download/xlsx")
    public String downloadXlsx(@RequestParam String month,
                              @RequestParam Long accountId) {
        // TODO: implement XLSX download
        return "redirect:/web/statements";
    }
}

