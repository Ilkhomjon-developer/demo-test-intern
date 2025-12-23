package com.example.demo.dto;

import com.example.demo.enums.Currency;
import com.example.demo.enums.Purpose;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionDTO {

    private UUID transactionId;       // Transactionning unik identifikatori
    private String externalId;        // Tashqi tizimdagi transaction identifikatori
    private UUID cardId;              // Card identifikatori
    private Long amount;              // Transaction miqdori
    private Long afterBalance;        // Transactiondan keyingi balans
    private Currency currency;        // Valyuta (UZS, USD)
    private Purpose purpose;          // DEBIT bo'lsa maqsadi (P2P, PAYMENT)
    private Long exchangeRate;        // Agar valyutalar farqli bo'lsa CBU kursi (tiyinlarda)
}