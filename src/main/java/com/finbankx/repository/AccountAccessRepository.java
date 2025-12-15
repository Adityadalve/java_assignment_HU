package com.finbankx.repository;

import com.finbankx.model.Account;
import com.finbankx.model.AccountAccess;
import com.finbankx.model.Permission;
import com.finbankx.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountAccessRepository extends JpaRepository<AccountAccess, Long> {
    List<AccountAccess> findByUser(User user);
    Optional<AccountAccess> findByUserAndAccountAndPermission(User user, Account account, Permission permission);
}

