package com.finbankx.service;

import com.finbankx.dto.CustomerRequest;
import com.finbankx.dto.CustomerResponse;
import com.finbankx.model.AccountAssignment;
import com.finbankx.model.Customer;
import com.finbankx.model.Role;
import com.finbankx.model.User;
import com.finbankx.repository.AccountAssignmentRepository;
import com.finbankx.repository.CustomerRepository;
import com.finbankx.util.EncryptionUtil;
import com.finbankx.util.MaskingUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountAssignmentRepository assignmentRepository;
    private final AuditService auditService;

    public CustomerService(CustomerRepository customerRepository,
                           AccountAssignmentRepository assignmentRepository,
                           AuditService auditService) {
        this.customerRepository = customerRepository;
        this.assignmentRepository = assignmentRepository;
        this.auditService = auditService;
    }

    @Transactional
    public CustomerResponse create(@NonNull CustomerRequest request, @NonNull User owner) {
        Customer c = new Customer();
        c.setName(request.getName());
        c.setEmail(request.getEmail());
        c.setPhone(request.getPhone());
        c.setAddress(request.getAddress());
        c.setKycId(request.getKycId());
        c.setOwner(owner);
        c.setEncryptionVersion(EncryptionUtil.getEncryptionVersion());
        c.setLastEncryptedOn(LocalDateTime.now());
        Customer saved = customerRepository.save(c);
        auditService.record(owner.getId(), "CUSTOMER_CREATE", "Customer", saved.getId(), null);
        return toResponse(saved, owner);
    }

    public CustomerResponse get(@NonNull Long id, @NonNull User currentUser) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        ensureAccess(customer, currentUser);
        return toResponse(customer, currentUser);
    }

    public Page<CustomerResponse> list(@NonNull Pageable pageable, @NonNull User currentUser) {
        Page<Customer> page = customerRepository.findAll(pageable);
        return page.map(c -> toResponse(c, currentUser));
    }

    @Transactional
    public CustomerResponse update(@NonNull Long id, @NonNull CustomerRequest request, @NonNull User currentUser) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        ensureAccess(customer, currentUser);
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setKycId(request.getKycId());
        customer.setEncryptionVersion(EncryptionUtil.getEncryptionVersion());
        customer.setLastEncryptedOn(LocalDateTime.now());
        Customer saved = customerRepository.save(customer);
        auditService.record(currentUser.getId(), "CUSTOMER_UPDATE", "Customer", saved.getId(), null);
        return toResponse(saved, currentUser);
    }

    private void ensureAccess(Customer customer, User user) {
        Role role = user.getRole();
        if (role == Role.ADMIN || role == Role.OPS) {
            return;
        }
        if (customer.getOwner().getId().equals(user.getId())) {
            return;
        }
        if (role == Role.BANKER) {
            Optional<AccountAssignment> assignment = assignmentRepository.findByBankerAndCustomer(user, customer);
            if (assignment.isPresent()) {
                return;
            }
        }
        throw new RuntimeException("Forbidden");
    }

    private CustomerResponse toResponse(Customer c, User viewer) {
        boolean full = canViewFull(c, viewer);
        return CustomerResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .email(full ? c.getEmail() : MaskingUtil.maskEmail(c.getEmail()))
                .phone(full ? c.getPhone() : MaskingUtil.maskPhone(c.getPhone()))
                .address(full ? c.getAddress() : "****")
                .kycId(c.getKycId())
                .build();
    }

    private boolean canViewFull(Customer c, User viewer) {
        if (viewer.getRole() == Role.ADMIN || viewer.getRole() == Role.OPS) return true;
        if (c.getOwner().getId().equals(viewer.getId())) return true;
        if (viewer.getRole() == Role.BANKER) {
            return assignmentRepository.findByBankerAndCustomer(viewer, c).isPresent();
        }
        return false;
    }
}

