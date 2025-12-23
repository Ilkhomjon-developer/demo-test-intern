package com.example.demo.dto;

import com.example.demo.enums.Currency;
import com.example.demo.enums.Purpose;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class WithdrawResponseDTO {

    private UUID transactionId;
    private String externalId;
    private UUID cardId;
    private long amount;
    private long afterBalance;
    private Currency currency;
    private Purpose purpose;
    private Long exchangeRate;
}
