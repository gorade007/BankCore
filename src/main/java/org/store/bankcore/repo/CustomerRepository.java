package org.store.bankcore.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.store.bankcore.entity.Customer;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer,Long> {

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByCustomerId(String customerId);

    boolean existsByEmail(String email);

    boolean existsByCustomerId(String customerId);
}
