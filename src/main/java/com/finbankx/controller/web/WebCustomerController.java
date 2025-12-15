package com.finbankx.controller.web;

import com.finbankx.dto.CustomerRequest;
import com.finbankx.dto.CustomerResponse;
import com.finbankx.model.User;
import com.finbankx.repository.CustomerRepository;
import com.finbankx.security.UserPrincipal;
import com.finbankx.service.CustomerService;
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
@RequestMapping("/web/customers")
public class WebCustomerController {
    
    private final CustomerService customerService;
    private final CustomerRepository customerRepository;
    
    public WebCustomerController(CustomerService customerService, CustomerRepository customerRepository) {
        this.customerService = customerService;
        this.customerRepository = customerRepository;
    }
    
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal,
            Model model) {
        
        User user = new User();
        user.setId(principal.getId());
        user.setRole(principal.getRole());
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdOn"));
        Page<CustomerResponse> customers = customerService.list(pageable, user);
        
        model.addAttribute("customers", customers);
        return "customers/list";
    }
    
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("customerRequest", new CustomerRequest());
        return "customers/create";
    }
    
    @PostMapping("/create")
    public String create(@ModelAttribute CustomerRequest request,
                        @AuthenticationPrincipal UserPrincipal principal,
                        RedirectAttributes redirectAttributes) {
        try {
            User user = new User();
            user.setId(principal.getId());
            user.setRole(principal.getRole());
            
            CustomerResponse response = customerService.create(request, user);
            redirectAttributes.addFlashAttribute("success", "Customer created successfully! Customer ID: " + response.getId());
            return "redirect:/web/customers";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create customer: " + e.getMessage());
            return "redirect:/web/customers/create";
        }
    }
    
    @GetMapping("/my-profile")
    public String myProfile(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        User user = new User();
        user.setId(principal.getId());
        user.setRole(principal.getRole());
        
        // Find customer owned by this user
        var customerOpt = customerRepository.findByOwnerId(principal.getId());
        if (customerOpt.isPresent()) {
            CustomerResponse customer = customerService.get(customerOpt.get().getId(), user);
            model.addAttribute("customer", customer);
            model.addAttribute("hasCustomer", true);
        } else {
            model.addAttribute("hasCustomer", false);
            model.addAttribute("customerRequest", new CustomerRequest());
        }
        return "customers/profile";
    }
}

