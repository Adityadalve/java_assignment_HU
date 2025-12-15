package com.finbankx.controller;

import com.finbankx.dto.CustomerRequest;
import com.finbankx.dto.CustomerResponse;
import com.finbankx.security.UserPrincipal;
import com.finbankx.service.UserService;
import com.finbankx.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final UserService userService;

    public CustomerController(CustomerService customerService, UserService userService) {
        this.customerService = customerService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request,
                                                   @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        CustomerResponse response = customerService.create(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> get(@PathVariable Long id,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        return ResponseEntity.ok(customerService.get(id, user));
    }

    @GetMapping
    public ResponseEntity<Page<CustomerResponse>> list(Pageable pageable,
                                                       @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        return ResponseEntity.ok(customerService.list(pageable, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody CustomerRequest request,
                                                   @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        return ResponseEntity.ok(customerService.update(id, request, user));
    }
}

