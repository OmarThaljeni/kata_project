package com.java.kata.Sk.infrastructure.output.persistance.mapper;

import com.java.kata.Sk.domain.model.customer.Customer;
import com.java.kata.Sk.infrastructure.output.persistance.entity.CustomerEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CustomerPersistenceMapper {
    Customer toDomain(CustomerEntity entity);
    CustomerEntity toEntity(Customer domain);
}
