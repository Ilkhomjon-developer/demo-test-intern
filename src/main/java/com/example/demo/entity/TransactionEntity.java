package com.example.demo.entity;

import com.example.demo.enums.Currency;
import com.example.demo.enums.Purpose;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Getter
@Setter
public class TransactionEntity {

    @Id
    @GeneratedValue (strategy = GenerationType.UUID)
    private UUID id;

    private UUID cardId;

    private String externalId;

    private String idempotencyKey;

    private long amount;

    private long afterBalance;

    @Enumerated(EnumType.STRING)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    private Purpose purpose;

    private Long exchangeRate;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
