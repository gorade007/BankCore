package org.store.bankcore.repo;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.store.bankcore.entity.UserCredential;

import java.util.Optional;

@Repository
public interface UserCredentialRepository
        extends JpaRepository<UserCredential, Long> {

    @Query("""
            SELECT uc
            FROM UserCredential uc
            JOIN FETCH uc.customer c
            WHERE uc.customer.id = :customerId
            """)
    Optional<UserCredential> findByCustomerId(@Param("customerId") Long customerId);

    @Query("""
            SELECT uc
            FROM UserCredential uc
            JOIN FETCH uc.customer c
            WHERE LOWER(c.email) = LOWER(:email)
            """)
    Optional<UserCredential> findByCustomerEmail(
            @Param("email") String email
    );
}
