package com.java.kata.Sk.infrastructure.input.rest.mapper;

import com.java.kata.Sk.domain.model.customer.Customer;
import com.java.kata.Sk.infrastructure.input.rest.dto.request.CustomerRequest;
import com.java.kata.Sk.infrastructure.input.rest.dto.response.CustomerResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerApiMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "budget", source = "budget", defaultValue = "0.00")
    Customer toDomain(CustomerRequest request);


    CustomerResponse toResponse(Customer domain);
}
