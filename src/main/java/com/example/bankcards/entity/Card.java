package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "cards")
@Data
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String cardNumber; // Хранится зашифрованным

    @Column(length = 4)
    private String lastFourDigits; // Последние 4 цифры для поиска

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    private CardStatus status;

    private Double balance;
}