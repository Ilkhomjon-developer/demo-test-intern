package com.example.demo.repository;

import com.example.demo.entity.CardEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CardRepository extends CrudRepository<CardEntity, UUID> {

    Optional<CardEntity> findByIdempotencyKey(String idempotencyKey);

    Optional<CardEntity> findByCardId(UUID cardId);

    @Transactional
    @Modifying
    @Query("UPDATE CardEntity c SET c.status = 'BLOCKED' WHERE c.cardId = ?1")
    void updateStatusByCardId(UUID cardId);

    @Transactional
    @Modifying
    @Query("UPDATE CardEntity c SET c.status = 'ACTIVE' WHERE c.cardId = ?1")
    void updateStatusByCardIdToActive(UUID cardId);
}
