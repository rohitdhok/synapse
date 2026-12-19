package com.synapse.backend.service;

import com.synapse.backend.dto.FlashcardDTO;
import com.synapse.backend.entity.Deck;
import com.synapse.backend.entity.Flashcard;
import com.synapse.backend.entity.User;
import com.synapse.backend.exception.DeckNotFoundException;
import com.synapse.backend.exception.FlashcardNotFoundException;
import com.synapse.backend.repository.FlashcardRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FlashcardServiceTest {
    private FlashcardService flashcardService;

    @Mock
    private FlashcardRepository flashcardRepository;

    @Mock
    private DeckService deckService;

    @BeforeEach
    void setUp() {
        flashcardService = new FlashcardService(flashcardRepository, deckService);
    }

    @Test
    void testFlashcardSave() {
        UUID deckId = UUID.randomUUID();
        User user = new User("test@example.com");
        Deck deck = new Deck("Java", "Java learning deck", user);

        when(deckService.findDeck(deckId)).thenReturn(deck);
        when(flashcardRepository.save(any(Flashcard.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Flashcard result = flashcardService.createFlashcard("Is it working?", "If its green then yes, else no", deckId);

        assertEquals("Is it working?", result.getQuestion());
        assertEquals("If its green then yes, else no", result.getAnswer());
        assertEquals(deck, result.getDeck());

        verify(flashcardRepository).save(any(Flashcard.class));
    }

    @Test
    void shouldThrowExceptionWhenDeckDoesNotExists() {
        UUID deckId = UUID.randomUUID();

        when(deckService.findDeck(deckId)).thenThrow(DeckNotFoundException.class);
        assertThrows(
                DeckNotFoundException.class,
                () -> flashcardService.createFlashcard("Q", "A", deckId)
        );

        verify(flashcardRepository, never()).save(any(Flashcard.class));
    }

    @Test
    void shouldReturnFlashcardWhenItExists() {
        UUID flashcardId = UUID.randomUUID();
        User user = new User("test@example.com");
        Deck deck = new Deck("Java", "Just Java Things", user);
        Flashcard flashcard = new Flashcard("Question", "Answer", deck);

        when(flashcardRepository.findById(flashcardId)).thenReturn(Optional.of(flashcard));

        Flashcard result = flashcardService.findFlashcard(flashcardId);

        assertEquals(flashcard, result);
    }

    @Test
    void shouldReturnExceptionWhenFlashcardNotExists() {
        UUID flashcardId = UUID.randomUUID();

        when(flashcardRepository.findById(flashcardId)).thenReturn(Optional.empty());

        assertThrows(
                FlashcardNotFoundException.class,
                () -> flashcardService.findFlashcard(flashcardId)
        );

        verify(flashcardRepository).findById(flashcardId);
    }

    @Test
    void shouldReturnFlashcardsWhenDeckExists() {
        UUID deckId = UUID.randomUUID();
        User user = new User("test@example.com");
        Deck deck = new Deck("Java", "Just Java Things", user);

        List<Flashcard> flashcards = List.of(
                new Flashcard("Question1", "Answer1", deck),
                new Flashcard("Question2", "Answer2", deck)
        );

        when(flashcardRepository.findByDeckId(deckId)).thenReturn(flashcards);

        List<FlashcardDTO.FlashcardResponse> result = flashcardService.findByDeckId(deckId);

        assertEquals(2, result.size());
        assertEquals("Question1", result.getFirst().question());
        assertEquals("Answer1", result.getFirst().answer());

        verify(flashcardRepository).findByDeckId(deckId);
    }

    @Test
    void shouldReturnExceptionWhenDeckNotExists() {
        UUID deckId = UUID.randomUUID();

        when(deckService.findDeck(deckId)).thenThrow(DeckNotFoundException.class);

        assertThrows(
                DeckNotFoundException.class,
                () -> flashcardService.findByDeckId(deckId)
        );

        verify(flashcardRepository, never()).findByDeckId(deckId);
    }
}
