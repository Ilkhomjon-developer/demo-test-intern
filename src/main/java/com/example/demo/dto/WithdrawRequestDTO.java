package com.example.demo.dto;

import com.example.demo.enums.Currency;
import com.example.demo.enums.Purpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WithdrawRequestDTO {

    @NotBlank
    private String externalId;

    @NotNull
    @Positive
    private Long amount;

    private Currency currency = Currency.UZS;

    @NotNull
    private Purpose purpose;
}
