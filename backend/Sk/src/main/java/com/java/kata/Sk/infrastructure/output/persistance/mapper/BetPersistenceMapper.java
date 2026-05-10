package com.java.kata.Sk.infrastructure.output.persistance.mapper;

import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.infrastructure.output.persistance.entity.BetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BetPersistenceMapper {
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "auctionId", source = "auction.id")
    Bet toDomain(BetEntity entity);


    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "auction", ignore = true)
    BetEntity toEntity(Bet domain);
}
