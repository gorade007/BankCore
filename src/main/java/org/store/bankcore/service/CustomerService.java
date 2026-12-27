package org.store.bankcore.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;



import org.store.bankcore.dto.CreateCustomerRequest;
import org.store.bankcore.dto.CustomerResponse;

import org.store.bankcore.entity.Customer;
import org.store.bankcore.entity.UserCredential;
import org.store.bankcore.repo.CustomerRepository;
import org.store.bankcore.repo.UserCredentialRepository;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserCredentialRepository userCredentialRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Injection
    public CustomerService(
            CustomerRepository customerRepository,
            UserCredentialRepository userCredentialRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.customerRepository = customerRepository;
        this.userCredentialRepository = userCredentialRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {

        // 1. Normalize email
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 2. Check duplicate email
        if (customerRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        // 3. Create customer
        Customer customer = new Customer();

        customer.setCustomerId("CUST-" + UUID.randomUUID());

        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(email);
        customer.setPhoneNumber(request.phoneNumber());
        customer.setStatus("ACTIVE");

        // 4. Set timestamps
        OffsetDateTime now = OffsetDateTime.now();

        customer.setCreatedAt(now);
        customer.setUpdatedAt(now);

        // 5. Save customer
        Customer savedCustomer = customerRepository.saveAndFlush(customer);

        // 6. Create authentication credentials
        UserCredential credential = new UserCredential();

        credential.setCustomer(savedCustomer);

        // Hash password using BCrypt
        String hashedPassword = passwordEncoder.encode(
                request.password()
        );

        credential.setPasswordHash(hashedPassword);

        credential.setRole("CUSTOMER");
        credential.setEnabled(true);

        // 7. Save credentials
        userCredentialRepository.saveAndFlush(credential);

        // 8. Return customer response
        return new CustomerResponse(
                savedCustomer.getId(),
                savedCustomer.getCustomerId(),
                savedCustomer.getFirstName(),
                savedCustomer.getLastName(),
                savedCustomer.getEmail(),
                savedCustomer.getPhoneNumber(),
                savedCustomer.getStatus()
        );
    }
}