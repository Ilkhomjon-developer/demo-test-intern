package com.example.demo.service;

import com.example.demo.dto.TopUpRequestDTO;
import com.example.demo.dto.TopUpResponseDTO;
import com.example.demo.entity.CardEntity;
import com.example.demo.entity.TransactionEntity;
import com.example.demo.enums.Purpose;
import com.example.demo.exceptions.BadRequestException;
import com.example.demo.exceptions.CardNotFoundException;
import com.example.demo.repository.CardRepository;
import com.example.demo.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreditService {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final ExchangeRateService exchangeRateService; // service to get CBU rate

    @Transactional
    public TopUpResponseDTO topUp(UUID cardId, String idempotencyKey, TopUpRequestDTO dto) throws CardNotFoundException, BadRequestException {

        // check idempotency
        Optional<TransactionEntity> existingTx = transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existingTx.isPresent()) {
            return mapToResponse(existingTx.get());
        }

        // find card
        CardEntity card = cardRepository.findById(cardId).orElseThrow(() -> new CardNotFoundException("Card not found"));

        if (card.getStatus() != com.example.demo.enums.CardStatus.ACTIVE) {
            throw new BadRequestException("incompatible_status");
        }

        // calculate top up amount
        Long topUpAmount = dto.getAmount();
        Long exchangeRate = null;

        if (dto.getCurrency() != null && dto.getCurrency() != card.getCurrency()) {
            exchangeRate = (exchangeRateService.getCbuRate(dto.getCurrency(), card.getCurrency()));
            topUpAmount = topUpAmount*(exchangeRate);
        }

        // update balance
        card.setBalance(card.getBalance()+(topUpAmount));
        cardRepository.save(card);

        // save transaction
        TransactionEntity tx = new TransactionEntity();
        tx.setCardId(card.getCardId());
        tx.setExternalId(dto.getExternalId());
        tx.setIdempotencyKey(idempotencyKey);
        tx.setAmount((dto.getAmount()));
        tx.setAfterBalance(card.getBalance());
        tx.setCurrency(card.getCurrency());
        tx.setPurpose(Purpose.TOP_UP);
        tx.setExchangeRate(exchangeRate);


        transactionRepository.save(tx);

        return mapToResponse(tx);
    }

    private TopUpResponseDTO mapToResponse(TransactionEntity tx) {
        return TopUpResponseDTO.builder()
                .transactionId(tx.getId())
                .externalId(tx.getExternalId())
                .cardId(tx.getCardId())
                .amount(tx.getAmount())
                .afterBalance(tx.getAfterBalance())
                .currency(tx.getCurrency())
                .exchangeRate(tx.getExchangeRate())
                .build();
    }
}