package com.example.demo.service;

import com.example.demo.dto.TransactionDTO;
import com.example.demo.dto.WithdrawRequestDTO;
import com.example.demo.dto.WithdrawResponseDTO;
import com.example.demo.entity.CardEntity;
import com.example.demo.entity.TransactionEntity;
import com.example.demo.enums.CardStatus;
import com.example.demo.exceptions.BadRequestException;
import com.example.demo.exceptions.CardNotFoundException;
import com.example.demo.exceptions.ForbiddenException;
import com.example.demo.repository.CardRepository;
import com.example.demo.repository.FilterRepository;
import com.example.demo.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CardDebitService {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final ExchangeRateService exchangeRateService;
    private final FilterRepository filterRepository;

    public PageImpl<TransactionDTO> filter(TransactionDTO filter, int page, int size) {
        Page<TransactionEntity> result = filterRepository.filter(filter, page, size);

        long totalCount = result.getTotalElements();
        List<TransactionEntity> entityList = result.getContent();

        List<TransactionDTO> dtoList = new LinkedList<>();
        for (TransactionEntity entity : entityList) {
            TransactionDTO dto = new TransactionDTO();
            dto.setCardId(entity.getCardId());
            dto.setExternalId(entity.getExternalId());
            dto.setCurrency(entity.getCurrency());
            dto.setAmount(entity.getAmount());
            dto.setExchangeRate(entity.getExchangeRate());
            dto.setAfterBalance(entity.getAfterBalance());

            dtoList.add(dto);
        }

        PageRequest pageRequest = PageRequest.of(page, size);
        return new PageImpl<TransactionDTO>(dtoList, pageRequest, totalCount);
    }

    public WithdrawResponseDTO withdraw(UUID cardId, String idempotencyKey, WithdrawRequestDTO dto) {


        Optional<TransactionEntity> existingTx = transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existingTx.isPresent()) {
            return mapToResponse(existingTx.get());
        }


        CardEntity card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new BadRequestException("Card is not active");
        }


        long withdrawAmount = dto.getAmount();
        Long exchangeRate = null;

        if (dto.getCurrency() != card.getCurrency()) {
            exchangeRate = exchangeRateService.getCbuRate(dto.getCurrency(), card.getCurrency());
            withdrawAmount = withdrawAmount * exchangeRate;
        }

        if (card.getBalance() < withdrawAmount) {
            throw new BadRequestException("insufficient_funds");
        }


        card.setBalance(card.getBalance() - withdrawAmount);
        cardRepository.save(card);

        TransactionEntity tx = new TransactionEntity();

        tx.setCardId(card.getCardId());
        tx.setExternalId(dto.getExternalId());
        tx.setIdempotencyKey(idempotencyKey);
        tx.setAmount(dto.getAmount());
        tx.setAfterBalance(card.getBalance());
        tx.setCurrency(card.getCurrency());
        tx.setPurpose(dto.getPurpose());
        tx.setExchangeRate(exchangeRate);


        TransactionEntity savedTx = transactionRepository.save(tx);

        return mapToResponse(savedTx);
    }
    private WithdrawResponseDTO mapToResponse(TransactionEntity tx) {
        return WithdrawResponseDTO.builder()
                .transactionId(tx.getId())
                .externalId(tx.getExternalId())
                .cardId(tx.getCardId())
                .amount(tx.getAmount())
                .afterBalance(tx.getAfterBalance())
                .currency(tx.getCurrency())
                .purpose(tx.getPurpose())
                .exchangeRate(tx.getExchangeRate())
                .build();
    }



}

