package com.java.kata.Sk.infrastructure.output.persistance.mapper;


import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import com.java.kata.Sk.infrastructure.output.persistance.entity.AuctionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = {CustomerPersistenceMapper.class})
public interface AuctionPersistenceMapper {



    @Mapping(target = "status", source = "status", qualifiedByName = "stringToEnum")
    Auction toDomain(AuctionEntity entity);


    @Mapping(target = "status", source = "status", qualifiedByName = "enumToString")
    AuctionEntity toEntity(Auction domain);




    @Named("stringToEnum")
    default AuctionStatus stringToEnum(String status) {
        if (status == null) return null;
        return AuctionStatus.valueOf(status);
    }

    @Named("enumToString")
    default String enumToString(AuctionStatus status) {
        if (status == null) return null;
        return status.name();
    }
}
