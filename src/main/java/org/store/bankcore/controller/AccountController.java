package org.store.bankcore.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import org.store.bankcore.dto.CreateAccountRequest;
import org.store.bankcore.dto.AccountResponse;
import org.store.bankcore.service.AccountService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            Authentication authentication
    ) {

        Long customerId = Long.valueOf(authentication.getName());

        AccountResponse response = accountService.createAccount(
                customerId,
                request
        );

        return ResponseEntity
                .created(
                        URI.create("/api/v1/accounts/" + response.id())
                )
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getMyAccounts(
            Authentication authentication
    ) {

        Long customerId = Long.valueOf(authentication.getName());

        List<AccountResponse> accounts =
                accountService.getMyAccounts(customerId);

        return ResponseEntity.ok(accounts);
    }


    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccountById(
            @PathVariable Long accountId,
            Authentication authentication
    ) {

        Long customerId = Long.valueOf(authentication.getName());

        AccountResponse response = accountService.getAccountById(
                accountId,
                customerId
        );

        return ResponseEntity.ok(response);
    }
}