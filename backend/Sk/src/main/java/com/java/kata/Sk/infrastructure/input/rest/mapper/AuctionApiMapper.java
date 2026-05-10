package com.java.kata.Sk.infrastructure.input.rest.mapper;

import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import com.java.kata.Sk.infrastructure.input.rest.dto.request.AuctionRequest;
import com.java.kata.Sk.infrastructure.input.rest.dto.response.AuctionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface AuctionApiMapper {


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "currentWinner", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "currentWinningLimit", ignore = true)
    @Mapping(target = "status", constant = "OPEN")
    @Mapping(target = "currentPrice", source = "startPrice")
    Auction toDomain(AuctionRequest request);

    // Domain -> Response
    @Mapping(target = "status", source = "status", qualifiedByName = "statusToString")
    @Mapping(target = "currentWinnerName", source = "currentWinner.fullName")
    @Mapping(target = "currentWinnerId", source = "currentWinner.id")
    AuctionResponse toResponse(Auction domain);

    @Named("statusToString")
    default String statusToString(AuctionStatus status) {
        return status != null ? status.name() : null;
    }
}
