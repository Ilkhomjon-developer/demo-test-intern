package com.example.demo.entity;

import com.example.demo.enums.CardStatus;
import com.example.demo.enums.Currency;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "card")
public class CardEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID cardId;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardStatus status = CardStatus.ACTIVE;

    @Column(name = "initial_amount")
    private Long balance = 0L;

    @Column(name = "e_tag")
    private String eTag;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Currency currency = Currency.UZS;

    // Optional: Track idempotency
    @Column(unique = true)
    private String idempotencyKey;

    @Column(name = "created_at")
    @CreationTimestamp
    private LocalDateTime createdAt;


}

