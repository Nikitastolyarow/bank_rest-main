package com.example.bankcards.service;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardNumberMasker;
import com.example.bankcards.util.EncryptionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final EncryptionUtils encryptionUtils;

    @Transactional
    public CardDTO createCard(CardDTO cardDTO) {
        User owner = userRepository.findByUsername(cardDTO.getOwnerUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: " + cardDTO.getOwnerUsername()));
        Card card = new Card();
        card.setCardNumber(encryptionUtils.encrypt(cardDTO.getCardNumber()));
        card.setLastFourDigits(cardDTO.getCardNumber().substring(cardDTO.getCardNumber().length() - 4));
        card.setOwner(owner);
        card.setExpiryDate(cardDTO.getExpiryDate());
        card.setStatus(CardStatus.valueOf(cardDTO.getStatus()));
        card.setBalance(cardDTO.getBalance() != null ? cardDTO.getBalance() : 0.0);
        card = cardRepository.save(card);
        return mapToDTO(card);
    }

    public Page<CardDTO> getCards(String search, Pageable pageable) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (currentUser.getRoles().stream().anyMatch(role -> role.getName().equals("ADMIN"))) {
            return cardRepository.findAll(pageable).map(this::mapToDTO);
        }
        if (search != null && !search.isEmpty()) {
            return cardRepository.findByOwnerAndLastFourDigitsContaining(currentUser, search, pageable).map(this::mapToDTO);
        }
        return cardRepository.findByOwner(currentUser, pageable).map(this::mapToDTO);
    }

    @Transactional
    public CardDTO blockCard(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена: " + id));
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!currentUser.getId().equals(card.getOwner().getId()) &&
                !currentUser.getRoles().stream().anyMatch(role -> role.getName().equals("ADMIN"))) {
            throw new com.example.bankcards.exception.AccessDeniedException("Доступ запрещен");
        }
        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
        return mapToDTO(card);
    }

    @Transactional
    public CardDTO activateCard(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена: " + id));
        card.setStatus(CardStatus.ACTIVE);
        cardRepository.save(card);
        return mapToDTO(card);
    }

    @Transactional
    public void deleteCard(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена: " + id));
        cardRepository.delete(card);
    }

    private CardDTO mapToDTO(Card card) {
        CardDTO dto = new CardDTO();
        dto.setId(card.getId());
        dto.setCardNumber(CardNumberMasker.maskCardNumber(encryptionUtils.decrypt(card.getCardNumber())));
        dto.setOwnerUsername(card.getOwner().getUsername());
        dto.setExpiryDate(card.getExpiryDate());
        dto.setStatus(card.getStatus().name());
        dto.setBalance(card.getBalance());
        return dto;
    }
}