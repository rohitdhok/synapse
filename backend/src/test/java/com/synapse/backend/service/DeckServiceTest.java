package com.synapse.backend.service;

import com.synapse.backend.dto.DeckDTO;
import com.synapse.backend.entity.Deck;
import com.synapse.backend.entity.User;
import com.synapse.backend.exception.DeckNotFoundException;
import com.synapse.backend.exception.UserNotFoundException;
import com.synapse.backend.repository.DeckRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeckServiceTest {
    private DeckService deckService;

    @Mock
    private DeckRepository deckRepository;

    @Mock
    private UserService userService;

    @BeforeEach
    void setup() {
        deckService = new DeckService(deckRepository, userService);
    }

    @Test
    void shouldCreateDeckSuccessfully() {
        UUID userId = UUID.randomUUID();
        User user = new User("test@example.com");

        when(userService.findUser(userId)).thenReturn(user);
        when(deckRepository.save(any(Deck.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Deck result = deckService.createDeck("Java", "Just Java Things", userId);

        assertEquals("Java", result.getName());
        assertEquals("Just Java Things", result.getDescription());

        verify(userService).findUser(userId);
        verify(deckRepository).save(result);
    }

    @Test
    void shouldThrowExceptionWhenUserNotExists() {
        UUID userId = UUID.randomUUID();

        when(userService.findUser(userId)).thenThrow(UserNotFoundException.class);

        assertThrows(
                UserNotFoundException.class,
                () -> deckService.createDeck("Java", "Just Java Things", userId)
        );

        verify(userService).findUser(userId);
        verify(deckRepository, never()).save(any(Deck.class));
    }

    @Test
    void shouldReturnDeckWhenItExists() {
        UUID deckId = UUID.randomUUID();
        User user = new User("test@example.com");
        Deck deck = new Deck("Java", "Just Java Things", user);

        when(deckRepository.findById(deckId)).thenReturn(Optional.of(deck));

        Deck result = deckService.findDeck(deckId);

        assertEquals(deck, result);

        verify(deckRepository).findById(deckId);
    }

    @Test
    void shouldThrowExceptionWhenDeckDoesNotExists() {
        UUID deckId = UUID.randomUUID();

        when(deckRepository.findById(deckId)).thenReturn(Optional.empty());

        assertThrows(
                DeckNotFoundException.class,
                () -> deckService.findDeck(deckId)
        );

        verify(deckRepository).findById(deckId);
    }

    @Test
    void shouldReturnDecksWhenUserExists() {
        UUID userId = UUID.randomUUID();
        User user = new User("test@example.com");

        List<Deck> decks = List.of(
                new Deck("Java", "Java Things", user),
                new Deck("Python", "Python Things", user)
        );

        when(userService.findUser(userId)).thenReturn(user);
        when(deckRepository.findByUserId(userId)).thenReturn(decks);

        List<DeckDTO.DeckResponse> result = deckService.findByUserId(userId);

        assertEquals(2, result.size());
        assertEquals("Java", result.getFirst().name());
        assertEquals("Java Things", result.getFirst().description());

        verify(userService).findUser(userId);
        verify(deckRepository).findByUserId(userId);
    }

    @Test
    void shouldReturnExceptionWhenUserDoesNotExists() {
        UUID userId = UUID.randomUUID();

        when(userService.findUser(userId)).thenThrow(UserNotFoundException.class);

        assertThrows(
                UserNotFoundException.class,
                () -> deckService.findByUserId(userId)
        );

        verify(userService).findUser(userId);
        verify(deckRepository, never()).findByUserId(userId);
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoDecks() {
        UUID userId = UUID.randomUUID();
        User user = new User("test@example.com");
        List<Deck> decks = List.of();

        when(userService.findUser(userId)).thenReturn(user);
        when(deckRepository.findByUserId(userId)).thenReturn(decks);

        List<DeckDTO.DeckResponse> result = deckService.findByUserId(userId);

        assertTrue(result.isEmpty());

        verify(userService).findUser(userId);
        verify(deckRepository).findByUserId(userId);
    }
}
