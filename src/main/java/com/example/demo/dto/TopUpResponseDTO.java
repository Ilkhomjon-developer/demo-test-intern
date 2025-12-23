package com.example.demo.dto;

import com.example.demo.enums.Currency;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Builder
public class TopUpResponseDTO {

    private UUID transactionId;
    private String externalId;
    private UUID cardId;
    private Long amount;
    private Long afterBalance;
    private Currency currency;
    private Long exchangeRate;
}