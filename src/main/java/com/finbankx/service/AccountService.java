package com.finbankx.service;

import com.finbankx.dto.AccountRequest;
import com.finbankx.dto.AccountResponse;
import com.finbankx.model.*;
import com.finbankx.repository.*;
import com.finbankx.util.MaskingUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountAssignmentRepository assignmentRepository;
    private final AccountAccessRepository accessRepository;
    private final AuditService auditService;

    public AccountService(AccountRepository accountRepository,
                          CustomerRepository customerRepository,
                          AccountAssignmentRepository assignmentRepository,
                          AccountAccessRepository accessRepository,
                          AuditService auditService) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.assignmentRepository = assignmentRepository;
        this.accessRepository = accessRepository;
        this.auditService = auditService;
    }

    @Transactional
    public AccountResponse create(@NonNull AccountRequest request, @NonNull User actor) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        ensureAccountWrite(customer, actor);

        Account account = new Account();
        account.setAccountNo(request.getAccountNo());
        account.setType(request.getType());
        account.setStatus(request.getStatus());
        account.setCurrency(request.getCurrency());
        account.setCustomer(customer);
        account.setPath(buildPath(customer, request.getAccountNo()));
        
        // All users can set initial balance
        if (request.getInitialBalance() != null) {
            if (request.getInitialBalance().compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Initial balance cannot be negative");
            }
            account.setCurrentBalance(request.getInitialBalance());
        } else {
            // Default to zero if not specified
            account.setCurrentBalance(BigDecimal.ZERO);
        }
        
        Account saved = accountRepository.save(account);
        auditService.record(actor.getId(), "ACCOUNT_CREATE", "Account", saved.getId(), 
                request.getInitialBalance() != null ? "Initial balance: " + request.getInitialBalance() : null);
        return toResponse(saved, actor, false);
    }

    public AccountResponse get(@NonNull Long id, @NonNull User actor) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        ensureAccountRead(account, actor);
        return toResponse(account, actor, false);
    }

    public Page<AccountResponse> list(@NonNull Pageable pageable, @NonNull User actor) {
        Page<Account> page = accountRepository.findAll(pageable);
        return page.map(acc -> toResponse(acc, actor, true));
    }

    @Transactional
    public AccountResponse updateStatus(@NonNull Long id, @NonNull AccountStatus status, @NonNull User actor, String reason) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        ensureAccountWrite(account.getCustomer(), actor);
        account.setStatus(status);
        Account saved = accountRepository.save(account);
        auditService.record(actor.getId(), "ACCOUNT_STATUS_" + status.name(), "Account", saved.getId(), reason);
        return toResponse(saved, actor, false);
    }

    private void ensureAccountRead(Account account, User user) {
        Role role = user.getRole();
        if (role == Role.ADMIN || role == Role.OPS) return;
        if (account.getCustomer().getOwner().getId().equals(user.getId())) return;
        if (role == Role.BANKER) {
            Optional<AccountAssignment> assignment = assignmentRepository.findByBankerAndCustomer(user, account.getCustomer());
            if (assignment.isPresent()) return;
        }
        Optional<AccountAccess> access = accessRepository.findByUserAndAccountAndPermission(user, account, Permission.VIEW);
        if (access.isPresent()) return;
        throw new RuntimeException("Forbidden");
    }

    private void ensureAccountWrite(Customer customer, User user) {
        Role role = user.getRole();
        if (role == Role.ADMIN) return;
        if (role == Role.BANKER) {
            Optional<AccountAssignment> assignment = assignmentRepository.findByBankerAndCustomer(user, customer);
            if (assignment.isPresent()) return;
        }
        if (customer.getOwner().getId().equals(user.getId())) return;
        throw new RuntimeException("Forbidden");
    }

    private AccountResponse toResponse(Account account, User viewer, boolean maskAccountNo) {
        boolean full = canViewFull(account, viewer);
        String acctNo = maskAccountNo && !full ? MaskingUtil.maskAccountNo(account.getAccountNo()) : account.getAccountNo();
        return AccountResponse.builder()
                .id(account.getId())
                .accountNo(acctNo)
                .type(account.getType())
                .status(account.getStatus())
                .currency(account.getCurrency())
                .currentBalance(account.getCurrentBalance())
                .customerId(account.getCustomer().getId())
                .build();
    }

    private boolean canViewFull(Account account, User viewer) {
        if (viewer.getRole() == Role.ADMIN || viewer.getRole() == Role.OPS) return true;
        if (account.getCustomer().getOwner().getId().equals(viewer.getId())) return true;
        if (viewer.getRole() == Role.BANKER) {
            return assignmentRepository.findByBankerAndCustomer(viewer, account.getCustomer()).isPresent();
        }
        return accessRepository.findByUserAndAccountAndPermission(viewer, account, Permission.VIEW).isPresent();
    }

    private String buildPath(Customer customer, String accountNo) {
        // simple path for regex search: /region/branch/accountNo - placeholders for now
        return "/default/branch/" + accountNo;
    }
}

