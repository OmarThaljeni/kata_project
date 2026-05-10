package com.java.kata.Sk.application.service;

import com.java.kata.Sk.domain.exception.EmailAlreadyExistsException;
import com.java.kata.Sk.domain.model.customer.Customer;
import com.java.kata.Sk.application.port.in.ManageCustomerUseCase;
import com.java.kata.Sk.application.port.out.CustomerRepositoryPort;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerManagementService implements ManageCustomerUseCase {

    private final CustomerRepositoryPort customerRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Customer register(Customer customer) {

        if (customerRepo.findByEmail(customer.getEmail()).isPresent()) {

            throw new EmailAlreadyExistsException(customer.getEmail());
        }

        Customer customerToSave = Customer.builder()
                .fullName(customer.getFullName())
                .email(customer.getEmail())
                .budget(customer.getBudget())
                .password(passwordEncoder.encode(customer.getPassword()))
                .build();

        return customerRepo.save(customerToSave);
    }

    @Override
    public Customer login(String email, String rawPassword) {
        Customer customer = customerRepo.findByEmail(email)

                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur ou mot de passe incorrect"));

        if (!passwordEncoder.matches(rawPassword, customer.getPassword())) {

            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur ou mot de passe incorrect");
        }

        return customer;
    }

    @Override
    public Customer getCustomerById(Long id) {
        return customerRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("customer non trouvé"));
    }
}