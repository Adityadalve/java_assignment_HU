package com.finbankx.controller.web;

import com.finbankx.dto.TransferActionRequest;
import com.finbankx.dto.TransferRequestDto;
import com.finbankx.dto.TransferResponse;
import com.finbankx.model.Role;
import com.finbankx.model.TransferStatus;
import com.finbankx.model.User;
import com.finbankx.security.UserPrincipal;
import com.finbankx.service.AccountService;
import com.finbankx.service.TransferService;
import com.finbankx.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.lang.NonNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/web/transfers")
public class WebTransferController {
    
    private final TransferService transferService;
    private final AccountService accountService;
    private final UserService userService;
    
    public WebTransferController(TransferService transferService, AccountService accountService, UserService userService) {
        this.transferService = transferService;
        this.accountService = accountService;
        this.userService = userService;
    }
    
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) TransferStatus status,
            @AuthenticationPrincipal @NonNull UserPrincipal principal,
            Model model) {
        
        User user = userService.findById(principal.getId());
        user.setRole(principal.getRole());
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdOn"));
        Page<TransferResponse> transfers = transferService.list(pageable, user);
        
        model.addAttribute("transfers", transfers);
        model.addAttribute("statuses", TransferStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("isAdmin", principal.getRole() == Role.ADMIN);
        model.addAttribute("isBanker", principal.getRole() == Role.BANKER);
        return "transfers/list";
    }
    
    @GetMapping("/create")
    public String createForm(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        User user = new User();
        user.setId(principal.getId());
        user.setRole(principal.getRole());
        
        String idempotencyKey = UUID.randomUUID().toString();
        model.addAttribute("transferRequest", new TransferRequestDto());
        model.addAttribute("idempotencyKey", idempotencyKey);
        model.addAttribute("accounts", accountService.list(Pageable.unpaged(), user).getContent());
        
        return "transfers/create";
    }
    
    @PostMapping("/create")
    public String create(@ModelAttribute TransferRequestDto request,
                        @RequestParam String idempotencyKey,
                        @AuthenticationPrincipal UserPrincipal principal,
                        Model model) {
        try {
            User user = new User();
            user.setId(principal.getId());
            user.setRole(principal.getRole());
            
            request.setIdempotencyKey(idempotencyKey);
            TransferResponse response = transferService.request(request, user);
            
            model.addAttribute("transfer", response);
            model.addAttribute("success", true);
            return "transfers/result";
        } catch (Exception e) {
            // Reload form with error
            User user = new User();
            user.setId(principal.getId());
            user.setRole(principal.getRole());
            
            String newIdempotencyKey = UUID.randomUUID().toString();
            model.addAttribute("transferRequest", request);
            model.addAttribute("idempotencyKey", newIdempotencyKey);
            model.addAttribute("accounts", accountService.list(Pageable.unpaged(), user).getContent());
            model.addAttribute("errorMessage", "Transfer failed: " + e.getMessage());
            return "transfers/create";
        }
    }
    
    @GetMapping("/{id}/history")
    public String history(@PathVariable Long id, Model model) {
        // TODO: implement transfer version history
        model.addAttribute("transferId", id);
        model.addAttribute("versions", java.util.Collections.emptyList());
        return "transfers/history";
    }
    
    @GetMapping("/{id}/ledger")
    public String ledger(@PathVariable Long id, Model model) {
        // TODO: implement ledger view
        model.addAttribute("transferId", id);
        model.addAttribute("entries", java.util.Collections.emptyList());
        return "transfers/ledger";
    }

    @PostMapping("/{id}/authorize")
    public String authorize(@PathVariable @NonNull Long id,
                           @RequestParam(required = false) String reason,
                           @AuthenticationPrincipal @NonNull UserPrincipal principal,
                           RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(principal.getId());
            user.setRole(principal.getRole());
            
            TransferActionRequest request = new TransferActionRequest();
            request.setTransferId(id);
            request.setReason(reason);
            
            transferService.authorize(request, user);
            redirectAttributes.addFlashAttribute("success", "Transfer authorized successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to authorize transfer: " + e.getMessage());
        }
        return "redirect:/web/transfers";
    }

    @PostMapping("/{id}/post")
    public String post(@PathVariable @NonNull Long id,
                      @RequestParam(required = false) String reason,
                      @AuthenticationPrincipal @NonNull UserPrincipal principal,
                      RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(principal.getId());
            user.setRole(principal.getRole());
            
            TransferActionRequest request = new TransferActionRequest();
            request.setTransferId(id);
            request.setReason(reason);
            
            TransferResponse response = transferService.post(request, user);
            redirectAttributes.addFlashAttribute("success", 
                    "Transfer posted successfully! Ledger Transaction ID: " + response.getLedgerTxnId());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to post transfer: " + e.getMessage());
        }
        return "redirect:/web/transfers";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable @NonNull Long id,
                        @RequestParam(required = false) String reason,
                        @AuthenticationPrincipal @NonNull UserPrincipal principal,
                        RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(principal.getId());
            user.setRole(principal.getRole());
            
            TransferActionRequest request = new TransferActionRequest();
            request.setTransferId(id);
            request.setReason(reason);
            
            transferService.cancel(request, user);
            redirectAttributes.addFlashAttribute("success", "Transfer cancelled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to cancel transfer: " + e.getMessage());
        }
        return "redirect:/web/transfers";
    }
}

