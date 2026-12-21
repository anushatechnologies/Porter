package com.anushaporter.backend.repository;

import com.anushaporter.backend.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmailIgnoreCase(String email);

    default Optional<Customer> findByEmail(String email) {
        return email == null ? Optional.empty() : findByEmailIgnoreCase(email);
    }
}
