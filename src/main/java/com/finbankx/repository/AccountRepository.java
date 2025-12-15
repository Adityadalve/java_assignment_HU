package com.finbankx.repository;

import com.finbankx.model.Account;
import com.finbankx.model.AccountStatus;
import com.finbankx.model.AccountType;
import com.finbankx.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long>, JpaSpecificationExecutor<Account> {
    Optional<Account> findByAccountNo(String accountNo);
    List<Account> findByCustomer(Customer customer);
    long countByType(AccountType type);
    long countByStatus(AccountStatus status);
}

