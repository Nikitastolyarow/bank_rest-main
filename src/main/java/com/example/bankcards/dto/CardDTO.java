package com.example.bankcards.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CardDTO {
    private Long id;

    @NotNull(message = "Номер карты не должен быть пустым")
    @Pattern(regexp = "\\d{16}", message = "Номер карты должен состоять из 16 цифр")
    private String cardNumber; // Переименовано из maskedCardNumber

    @NotNull(message = "Имя пользователя не должно быть пустым")
    private String ownerUsername;

    @NotNull(message = "Срок действия не должен быть нулевым")
    private LocalDate expiryDate;

    @NotNull(message = "статус не должен быть нулевым")
    @Pattern(regexp = "ACTIVE|BLOCKED|EXPIRED", message = "Недопустимый статус")
    private String status;

    @NotNull(message = "баланс не должен быть нулевым")
    @PositiveOrZero(message = "баланс должен быть положительным")
    private Double balance;
}