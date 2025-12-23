package com.example.demo.service;

import com.example.demo.dto.CardRequestDTO;
import com.example.demo.dto.CardResponseDTO;
import com.example.demo.entity.CardEntity;
import com.example.demo.enums.CardStatus;
import com.example.demo.exceptions.BadRequestException;
import com.example.demo.exceptions.CardExsistException;
import com.example.demo.exceptions.CardNotFoundException;
import com.example.demo.repository.CardRepository;
import com.example.demo.util.CoreUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;

    private final int MAX_CARDS = 3;
    private final long MAX_AMOUNT = 10000;

    public CardResponseDTO createCard(String idempotencyKey, CardRequestDTO dto, String eTag) throws CardExsistException, BadRequestException {

        if(CoreUtils.isEmpty(idempotencyKey) || CoreUtils.isEmpty(dto)){

            throw new BadRequestException("missing_field");
        }

        if(CoreUtils.isEmpty(dto.getUserId()) || CoreUtils.isEmpty(dto.getCurrency()) || CoreUtils.isEmpty(dto.getStatus())){
            throw new BadRequestException("missing_field");
        }

        if(dto.getInitialAmount() > MAX_AMOUNT){
            throw new BadRequestException("amount exceeded");
        }


        Optional<CardEntity> optional = cardRepository.findByIdempotencyKey(idempotencyKey);

        if (optional.isPresent()){
            throw new CardExsistException(" Card with this Idempotency-Key has already been created before");
        }

        CardEntity entity = new CardEntity();
        entity.setUserId(dto.getUserId());
        entity.setBalance(dto.getInitialAmount());
        entity.setCurrency(dto.getCurrency());
        entity.setStatus(dto.getStatus());
        entity.setIdempotencyKey(idempotencyKey);
        entity.setETag(eTag);

        cardRepository.save(entity);
        return new CardResponseDTO(entity.getCardId(),entity.getUserId(),
                                    entity.getStatus(), entity.getBalance(),
                                    entity.getCurrency(), entity.getETag());

    }

    public CardResponseDTO getCard(UUID cardId) throws CardNotFoundException {


       Optional<CardEntity> optional = cardRepository.findByCardId(cardId);
       if (optional.isEmpty()){
           throw new CardNotFoundException("Card not found");
       }

        CardEntity entity = optional.get();
        return new CardResponseDTO(entity.getCardId(),entity.getUserId(),entity.getStatus(),entity.getBalance(),entity.getCurrency(), entity.getETag());
    }

    public CardResponseDTO blockCard(UUID cardId) throws CardNotFoundException {

        Optional<CardEntity> optional = cardRepository.findByCardId(cardId);

        if (optional.isEmpty()) {
            throw new CardNotFoundException("Card not found");
        }
        if (!optional.get().getStatus().equals(CardStatus.ACTIVE)) {
            throw new RuntimeException("Card is already blocked");
        }

        cardRepository.updateStatusByCardId(cardId);

        CardResponseDTO card = getCard(cardId);

        return card;
    }

    public CardResponseDTO unblockCard(UUID cardId) throws CardNotFoundException {
        Optional<CardEntity> optional = cardRepository.findByCardId(cardId);

        if (optional.isEmpty()) {
            throw new CardNotFoundException("Card not found");
        }
        if (optional.get().getStatus().equals(CardStatus.CLOSED)) {
            throw new RuntimeException("Card is already closed");
        }
        if (!optional.get().getStatus().equals(CardStatus.BLOCKED) ) {
            throw new RuntimeException("Card is already Active");
        }

        cardRepository.updateStatusByCardIdToActive(cardId);

        CardResponseDTO card = getCard(cardId);

        return card;
    }
}
