package org.store.bankcore.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.store.bankcore.entity.Account;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository
        extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(
            String accountNumber
    );

    boolean existsByAccountNumber(
            String accountNumber
    );

    List<Account> findByCustomer_Id(
            Long customerId
    );

    Optional<Account> findByIdAndCustomer_Id(
            Long accountId,
            Long customerId
    );
}