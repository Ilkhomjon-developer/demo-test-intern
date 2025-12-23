package com.example.demo.dto;

import com.example.demo.enums.Currency;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TopUpRequestDTO {

    @NotNull
    private String externalId;

    @NotNull
    private Long amount;

    private Currency currency = Currency.UZS; // default UZS
}