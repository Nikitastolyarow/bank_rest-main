package com.example.bankcards.service;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.AccessDeniedException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.EncryptionUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Тесты для сервиса управления картами.
 */
@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EncryptionUtils encryptionUtils;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CardService cardService;

    private User user;
    private User admin;
    private Card card;
    private CardDTO cardDTO;

    /**
     * Подготовка данных перед каждым тестом.
     */
    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setRoles(Set.of(new Role(1L, "USER")));

        admin = new User();
        admin.setId(2L);
        admin.setUsername("admin");
        admin.setRoles(Set.of(new Role(2L, "ADMIN")));

        card = new Card();
        card.setId(1L);
        card.setCardNumber("encrypted1234567890123456");
        card.setLastFourDigits("3456");
        card.setOwner(user);
        card.setExpiryDate(LocalDate.of(2026, 12, 31));
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(1000.0);

        cardDTO = new CardDTO();
        cardDTO.setId(1L);
        cardDTO.setCardNumber("1234567890123456");
        cardDTO.setOwnerUsername("testuser");
        cardDTO.setExpiryDate(LocalDate.of(2026, 12, 31));
        cardDTO.setStatus("ACTIVE");
        cardDTO.setBalance(1000.0);
    }

    /**
     * Проверяет создание карты для существующего пользователя.
     */
    @Test
    void testCreateCard_Success() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(encryptionUtils.encrypt("1234567890123456")).thenReturn("encrypted1234567890123456");
        when(encryptionUtils.decrypt("encrypted1234567890123456")).thenReturn("1234567890123456");
        when(cardRepository.save(any(Card.class))).thenReturn(card);

        CardDTO result = cardService.createCard(cardDTO);

        assertNotNull(result);
        assertEquals("**** **** **** 3456", result.getCardNumber());
        assertEquals("testuser", result.getOwnerUsername());
        assertEquals(CardStatus.ACTIVE.name(), result.getStatus());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    /**
     * Проверяет выброс исключения при создании карты для несуществующего пользователя.
     */
    @Test
    void testCreateCard_UserNotFound() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cardService.createCard(cardDTO));
        assertEquals("Пользователь не найден: testuser", exception.getMessage());
    }

    /**
     * Проверяет получение списка карт для администратора.
     */
    @Test
    void testGetCards_Admin() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(admin);
        SecurityContextHolder.setContext(securityContext);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Card> page = new PageImpl<>(List.of(card));
        when(cardRepository.findAll(pageable)).thenReturn(page);
        when(encryptionUtils.decrypt("encrypted1234567890123456")).thenReturn("1234567890123456");

        Page<CardDTO> result = cardService.getCards(null, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("**** **** **** 3456", result.getContent().get(0).getCardNumber());
        verify(cardRepository, times(1)).findAll(pageable);
    }

    /**
     * Проверяет получение списка карт для пользователя с поиском.
     */
    @Test
    void testGetCards_UserWithSearch() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(user);
        SecurityContextHolder.setContext(securityContext);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Card> page = new PageImpl<>(List.of(card));
        when(cardRepository.findByOwnerAndLastFourDigitsContaining(user, "3456", pageable)).thenReturn(page);
        when(encryptionUtils.decrypt("encrypted1234567890123456")).thenReturn("1234567890123456");

        Page<CardDTO> result = cardService.getCards("3456", pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("**** **** **** 3456", result.getContent().get(0).getCardNumber());
        verify(cardRepository, times(1)).findByOwnerAndLastFourDigitsContaining(user, "3456", pageable);
    }

    /**
     * Проверяет блокировку карты владельцем.
     */
    @Test
    void testBlockCard_SuccessByOwner() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(user);
        SecurityContextHolder.setContext(securityContext);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(encryptionUtils.decrypt("encrypted1234567890123456")).thenReturn("1234567890123456");
        when(cardRepository.save(any(Card.class))).thenReturn(card);

        CardDTO result = cardService.blockCard(1L);

        assertEquals(CardStatus.BLOCKED.name(), result.getStatus());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    /**
     * Проверяет выброс исключения при попытке блокировки карты не владельцем.
     */
    @Test
    void testBlockCard_AccessDenied() {
        User anotherUser = new User();
        anotherUser.setId(3L);
        anotherUser.setUsername("anotheruser");
        anotherUser.setRoles(Set.of(new Role(3L, "USER")));

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(anotherUser);
        SecurityContextHolder.setContext(securityContext);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> cardService.blockCard(1L));
        assertEquals("Доступ запрещен", exception.getMessage());
    }

    /**
     * Проверяет активацию карты администратором.
     */
    @Test
    void testActivateCard_Success() {
        card.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(encryptionUtils.decrypt("encrypted1234567890123456")).thenReturn("1234567890123456");
        when(cardRepository.save(any(Card.class))).thenReturn(card);

        CardDTO result = cardService.activateCard(1L);

        assertEquals(CardStatus.ACTIVE.name(), result.getStatus());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    /**
     * Проверяет выброс исключения при попытке активации несуществующей карты.
     */
    @Test
    void testActivateCard_CardNotFound() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cardService.activateCard(1L));
        assertEquals("Карта не найдена: 1", exception.getMessage());
    }

    /**
     * Проверяет удаление карты.
     */
    @Test
    void testDeleteCard_Success() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        cardService.deleteCard(1L);

        verify(cardRepository, times(1)).delete(card);
    }


    @Test
    void testDeleteCard_CardNotFound() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> cardService.deleteCard(1L));
        assertEquals("Карта не найдена: 1", exception.getMessage());
    }
}
