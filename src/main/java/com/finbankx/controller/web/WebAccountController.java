package com.finbankx.controller.web;

import com.finbankx.dto.AccountRequest;
import com.finbankx.dto.AccountResponse;
import com.finbankx.model.AccountStatus;
import com.finbankx.model.AccountType;
import com.finbankx.model.Customer;
import com.finbankx.model.User;
import com.finbankx.repository.CustomerRepository;
import com.finbankx.security.UserPrincipal;
import com.finbankx.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/web/accounts")
public class WebAccountController {
    
    private final AccountService accountService;
    private final CustomerRepository customerRepository;
    
    public WebAccountController(AccountService accountService, CustomerRepository customerRepository) {
        this.accountService = accountService;
        this.customerRepository = customerRepository;
    }
    
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) AccountType type,
            @RequestParam(required = false) AccountStatus status,
            @AuthenticationPrincipal UserPrincipal principal,
            Model model) {
        
        User user = new User();
        if (principal != null) {
            user.setId(principal.getId());
            user.setRole(principal.getRole());
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdOn"));
        Page<AccountResponse> accounts = accountService.list(pageable, user);
        
        model.addAttribute("accounts", accounts);
        model.addAttribute("types", AccountType.values());
        model.addAttribute("statuses", AccountStatus.values());
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedStatus", status);
        
        return "accounts/list";
    }
    
    @GetMapping("/create")
    public String createForm(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        // Check if user has a customer profile
        var customerOpt = customerRepository.findByOwnerId(principal.getId());
        if (customerOpt.isEmpty()) {
            model.addAttribute("errorMessage", "Please create a customer profile first before creating an account.");
            model.addAttribute("redirectUrl", "/web/customers/create");
            return "accounts/create";
        }
        
        Customer customer = customerOpt.get();
        AccountRequest accountRequest = new AccountRequest();
        accountRequest.setCustomerId(customer.getId());
        accountRequest.setStatus(AccountStatus.ACTIVE);
        accountRequest.setCurrency("USD");
        
        model.addAttribute("accountRequest", accountRequest);
        model.addAttribute("types", AccountType.values());
        model.addAttribute("statuses", AccountStatus.values());
        model.addAttribute("customerId", customer.getId());
        model.addAttribute("isAdmin", principal.getRole().name().equals("ADMIN"));
        return "accounts/create";
    }
    
    @PostMapping("/create")
    public String create(@ModelAttribute AccountRequest request,
                        @AuthenticationPrincipal UserPrincipal principal,
                        RedirectAttributes redirectAttributes) {
        try {
            User user = new User();
            user.setId(principal.getId());
            user.setRole(principal.getRole());
            accountService.create(request, user);
            redirectAttributes.addFlashAttribute("success", "Account created successfully!");
            return "redirect:/web/accounts";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create account: " + e.getMessage());
            return "redirect:/web/accounts/create";
        }
    }
}

