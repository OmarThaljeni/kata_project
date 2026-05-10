package com.java.kata.Sk.infrastructure.output.persistance.adapter;

import com.java.kata.Sk.application.port.out.AuctionRepositoryPort;
import com.java.kata.Sk.domain.model.auction.Auction;
import com.java.kata.Sk.domain.model.auction.AuctionStatus;
import com.java.kata.Sk.infrastructure.output.persistance.entity.AuctionEntity;
import com.java.kata.Sk.infrastructure.output.persistance.mapper.AuctionPersistenceMapper;
import com.java.kata.Sk.infrastructure.output.persistance.repository.SpringDataAuctionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional
public class AuctionJpaAdapter implements AuctionRepositoryPort {

    private final SpringDataAuctionRepository jpaRepository;
    private final AuctionPersistenceMapper mapper;

    @Override
    public Auction save(Auction auction) {

        AuctionEntity entity = mapper.toEntity(auction);

        AuctionEntity savedEntity = jpaRepository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Auction> findById(Long id) {

        return jpaRepository.findByIdWithWinner(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Auction> findAll() {

        return jpaRepository.findAllWithWinner()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteAll() {

        jpaRepository.deleteAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Auction> findAllOpenAndExpired(LocalDateTime now) {

        return jpaRepository.findAllWithWinnerByStatusAndEndTimeBefore(
                        AuctionStatus.OPEN,
                        now
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Auction> findAllNotClosed() {

        return jpaRepository.findAllWithWinnerByStatusNot(AuctionStatus.CLOSED)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuctionEntity> findAllWithWinnerByStatus(AuctionStatus status) {

        return jpaRepository.findAllWithWinnerByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AuctionEntity> findByIdWithWinner(Long id) {

        return jpaRepository.findByIdWithWinner(id);
    }
}