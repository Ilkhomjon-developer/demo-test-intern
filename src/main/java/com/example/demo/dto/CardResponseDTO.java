package com.example.demo.dto;

import com.example.demo.enums.CardStatus;
import com.example.demo.enums.Currency;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardResponseDTO {

    private UUID cardId;
    private Long userId;
    private CardStatus status;
    private Long balance;
    private Currency currency;
    private String eTag;

}
