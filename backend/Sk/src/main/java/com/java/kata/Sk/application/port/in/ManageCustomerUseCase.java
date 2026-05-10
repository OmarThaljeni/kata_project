package com.java.kata.Sk.application.port.in;

import com.java.kata.Sk.domain.model.customer.Customer;

public interface ManageCustomerUseCase {
    Customer register(Customer customer);
    Customer login(String email, String password);
    Customer getCustomerById(Long id);
}
