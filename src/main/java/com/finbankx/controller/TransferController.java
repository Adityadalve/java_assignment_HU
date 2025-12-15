package com.finbankx.controller;

import com.finbankx.dto.TransferActionRequest;
import com.finbankx.dto.TransferRequestDto;
import com.finbankx.dto.TransferResponse;
import com.finbankx.security.UserPrincipal;
import com.finbankx.service.TransferService;
import com.finbankx.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;
    private final UserService userService;

    public TransferController(TransferService transferService, UserService userService) {
        this.transferService = transferService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> request(@Valid @RequestBody TransferRequestDto request,
                                                    @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        TransferResponse response = transferService.request(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/authorize")
    public ResponseEntity<TransferResponse> authorize(@Valid @RequestBody TransferActionRequest request,
                                                      @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        return ResponseEntity.ok(transferService.authorize(request, user));
    }

    @PostMapping("/cancel")
    public ResponseEntity<TransferResponse> cancel(@Valid @RequestBody TransferActionRequest request,
                                                   @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        return ResponseEntity.ok(transferService.cancel(request, user));
    }

    @PostMapping("/post")
    public ResponseEntity<TransferResponse> post(@Valid @RequestBody TransferActionRequest request,
                                                 @AuthenticationPrincipal UserPrincipal principal) {
        var user = userService.findById(principal.getId());
        return ResponseEntity.ok(transferService.post(request, user));
    }
}

