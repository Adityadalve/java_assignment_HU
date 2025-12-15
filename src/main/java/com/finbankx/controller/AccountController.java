package com.finbankx.controller;

import com.finbankx.dto.AccountRequest;
import com.finbankx.dto.AccountResponse;
import com.finbankx.model.AccountStatus;
import com.finbankx.security.UserPrincipal;
import com.finbankx.service.AccountService;
import com.finbankx.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final UserService userService;

    public AccountController(AccountService accountService, UserService userService) {
        this.accountService = accountService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody AccountRequest request,
                                                  @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        AccountResponse response = accountService.create(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> get(@PathVariable Long id,
                                               @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        return ResponseEntity.ok(accountService.get(id, user));
    }

    @GetMapping
    public ResponseEntity<Page<AccountResponse>> list(Pageable pageable,
                                                      @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        return ResponseEntity.ok(accountService.list(pageable, user));
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<AccountResponse> updateStatus(@PathVariable Long id,
                                                        @RequestParam AccountStatus status,
                                                        @RequestParam(required = false) String reason,
                                                        @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        return ResponseEntity.ok(accountService.updateStatus(id, status, user, reason));
    }
}

