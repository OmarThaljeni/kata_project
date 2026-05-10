package com.java.kata.Sk.infrastructure.output.persistance.adapter;

import com.java.kata.Sk.domain.model.customer.Customer;
import com.java.kata.Sk.application.port.out.CustomerRepositoryPort;
import com.java.kata.Sk.infrastructure.output.persistance.mapper.CustomerPersistenceMapper;
import com.java.kata.Sk.infrastructure.output.persistance.repository.SpringDataCustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CustomerJpaAdapter implements CustomerRepositoryPort {

    private final SpringDataCustomerRepository jpaRepository;
    private final CustomerPersistenceMapper mapper;

    @Override
    public Optional<Customer> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Customer save(Customer customer) {
        var entity = mapper.toEntity(customer);
        var saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public void deleteAll() {
        jpaRepository.deleteAll();
    }
}
