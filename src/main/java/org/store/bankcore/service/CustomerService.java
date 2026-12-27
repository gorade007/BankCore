package org.store.bankcore.service;



import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.store.bankcore.CustomerRepository;
import org.store.bankcore.dto.CreateCustomerRequest;
import org.store.bankcore.dto.CustomerResponse;
import org.store.bankcore.entity.Customer;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (customerRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        Customer customer = new Customer();

        customer.setCustomerId("CUST-" + UUID.randomUUID());
        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(email);
        customer.setPhoneNumber(request.phoneNumber());
        customer.setStatus("ACTIVE");
        
        OffsetDateTime now = OffsetDateTime.now();
        customer.setCreatedAt(now);
        customer.setUpdatedAt(now);

        try {
            Customer saved = customerRepository.saveAndFlush(customer);

            return new CustomerResponse(
                    saved.getId(),
                    saved.getCustomerId(),
                    saved.getFirstName(),
                    saved.getLastName(),
                    saved.getEmail(),
                    saved.getPhoneNumber(),
                    saved.getStatus()
            );


        } catch (DataIntegrityViolationException ex) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Customer already exists or violates a database constraint",
                    ex
            );
        }
    }
}