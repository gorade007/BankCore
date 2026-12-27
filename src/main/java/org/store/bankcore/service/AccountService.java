package org.store.bankcore.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.store.bankcore.repo.CustomerRepository;
import org.store.bankcore.repo.AccountRepository;

import org.store.bankcore.dto.CreateAccountRequest;
import org.store.bankcore.dto.AccountResponse;

import org.store.bankcore.entity.Customer;
import org.store.bankcore.entity.Account;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository
    ) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public AccountResponse createAccount(
            Long customerId,
            CreateAccountRequest request
    ) {

        // 1. Find authenticated customer
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        // 2. Check customer status
        if (!"ACTIVE".equals(customer.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer is not active"
            );
        }

        // 3. Create account
        Account account = new Account();

        account.setCustomer(customer);

        account.setAccountNumber(
                "ACC-" + UUID.randomUUID()
        );

        account.setAccountType(request.accountType());

        account.setCurrency("INR");

        account.setBalance(BigDecimal.ZERO.setScale(4));

        account.setStatus("ACTIVE");

        // 4. Save account
        Account saved = accountRepository.saveAndFlush(account);

        // 5. Return response
        return new AccountResponse(
                saved.getId(),
                saved.getAccountNumber(),
                saved.getAccountType(),
                saved.getCurrency(),
                saved.getBalance(),
                saved.getStatus()
        );
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts(Long customerId) {

        return accountRepository.findByCustomer_Id(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountById(
            Long accountId,
            Long customerId
    ) {

        Account account = accountRepository
                .findByIdAndCustomer_Id(accountId, customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        return mapToResponse(account);
    }


    private AccountResponse mapToResponse(Account account) {

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getCurrency(),
                account.getBalance(),
                account.getStatus()
        );
    }
}