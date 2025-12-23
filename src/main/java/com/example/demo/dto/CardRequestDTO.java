package com.example.demo.dto;

import com.example.demo.enums.CardStatus;
import com.example.demo.enums.Currency;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CardRequestDTO {


    private Long userId;
    private CardStatus status;
    private Long initialAmount;
    private Currency currency;

}
