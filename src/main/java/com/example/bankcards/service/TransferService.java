package com.example.bankcards.service;

import com.example.bankcards.dto.TransferDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InsufficientBalanceException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CardRepository cardRepository;

    @Transactional
    public void transfer(TransferDTO transferDTO) {
        Card fromCard = cardRepository.findById(transferDTO.getFromCardId())
                .orElseThrow(() -> new ResourceNotFoundException("Исходная карта не найдена: " + transferDTO.getFromCardId()));
        Card toCard = cardRepository.findById(transferDTO.getToCardId())
                .orElseThrow(() -> new ResourceNotFoundException("Карта назначения не найдена: " + transferDTO.getToCardId()));

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!fromCard.getOwner().getId().equals(currentUser.getId()) ||
                !toCard.getOwner().getId().equals(currentUser.getId())) {
            throw new com.example.bankcards.exception.AccessDeniedException("Переводы возможны только между собственными картами");
        }

        if (fromCard.getStatus() != CardStatus.ACTIVE || toCard.getStatus() != CardStatus.ACTIVE) {
            throw new com.example.bankcards.exception.AccessDeniedException("Одна или обе карты неактивны");
        }

        if (fromCard.getExpiryDate().isBefore(java.time.LocalDate.now())) {
            fromCard.setStatus(CardStatus.EXPIRED);
            cardRepository.save(fromCard);
            throw new com.example.bankcards.exception.AccessDeniedException("Срок действия исходной карты истек");
        }

        if (toCard.getExpiryDate().isBefore(java.time.LocalDate.now())) {
            toCard.setStatus(CardStatus.EXPIRED);
            cardRepository.save(toCard);
            throw new com.example.bankcards.exception.AccessDeniedException("Срок действия целевой карты истек");
        }

        if (fromCard.getBalance() < transferDTO.getAmount()) {
            throw new InsufficientBalanceException("Недостаточный баланс на исходной карте");
        }

        fromCard.setBalance(fromCard.getBalance() - transferDTO.getAmount());
        toCard.setBalance(toCard.getBalance() + transferDTO.getAmount());
        cardRepository.save(fromCard);
        cardRepository.save(toCard);
    }
}