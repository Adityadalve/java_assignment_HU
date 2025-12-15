package com.finbankx.repository;

import com.finbankx.model.AccountAssignment;
import com.finbankx.model.Customer;
import com.finbankx.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountAssignmentRepository extends JpaRepository<AccountAssignment, Long> {
    List<AccountAssignment> findByBanker(User banker);
    Optional<AccountAssignment> findByBankerAndCustomer(User banker, Customer customer);
}

