package com.java.kata.Sk.infrastructure.input.rest.mapper;

import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.infrastructure.input.rest.dto.BetDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BetApiMapper {

    BetDTO toDTO(Bet bet);


    List<BetDTO> toDTOList(List<Bet> bets);
}