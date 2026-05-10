package com.java.kata.Sk.infrastructure.output.persistance.adapter;

import com.java.kata.Sk.domain.model.bet.Bet;
import com.java.kata.Sk.application.port.out.BetRepositoryPort;
import com.java.kata.Sk.infrastructure.output.persistance.entity.BetEntity;
import com.java.kata.Sk.infrastructure.output.persistance.repository.SpringDataAuctionRepository;
import com.java.kata.Sk.infrastructure.output.persistance.repository.SpringDataBetRepository;
import com.java.kata.Sk.infrastructure.output.persistance.repository.SpringDataCustomerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.java.kata.Sk.infrastructure.output.persistance.mapper.BetPersistenceMapper;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BetJpaAdapter implements BetRepositoryPort {
    private final SpringDataBetRepository   betRepository;
    private final SpringDataCustomerRepository customerRepository;
    private final SpringDataAuctionRepository auctionRepository;
    private final BetPersistenceMapper mapper;


    @Override
    public Bet save(final Bet bet) {
        BetEntity entity = mapper.toEntity(bet);

        entity.setCustomer(customerRepository.findById(bet.getCustomerId())
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + bet.getCustomerId())));

        entity.setAuction(auctionRepository.findById(bet.getAuctionId())
                .orElseThrow(() -> new EntityNotFoundException("Auction not found: " + bet.getAuctionId())));

        return mapper.toDomain(betRepository.save(entity));
    }

    @Override
    public void deleteAll() {
        betRepository.deleteAll();
    }

    @Override
    public Optional<Bet> findTopByAuctionIdAndCustomerIdOrderByAmountDesc(Long auctionId, Long customerId) {
        return betRepository.findTopByAuctionIdAndCustomer_IdOrderByAmountDesc(auctionId, customerId)
                .map(mapper::toDomain);
    }

    @Override
    public List<Bet> findAllByAuctionId(final Long auctionId) {
        return betRepository.findByAuctionId(auctionId).stream()
                .map(mapper::toDomain)
                .toList();
    }

}
