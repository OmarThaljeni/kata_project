package com.java.kata.Sk.application.port.out;

import com.java.kata.Sk.domain.model.customer.Customer;

import java.util.Optional;

public interface CustomerRepositoryPort {
    Optional<Customer> findById(Long id);
    Customer save(Customer customer);
    Optional<Customer> findByEmail(String email);
    boolean existsByEmail(String email);
    void deleteAll();


}
