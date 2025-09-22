package com.example.bankcards.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class TransferDTO {

    @NotNull(message = "Идентификатор исходной карты не должен быть пустым")
    private Long fromCardId;

    @NotNull(message = "Идентификатор целевой карты не должен быть пустым")
    private Long toCardId;

    @NotNull(message = "Сумма перевода не должна быть пустой")
    @Positive(message = "Сумма перевода должна быть положительной")
    private Double amount;
}
