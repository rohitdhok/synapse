package com.synapse.backend.controller;

import com.synapse.backend.dto.FlashcardDTO;
import com.synapse.backend.entity.Deck;
import com.synapse.backend.entity.Flashcard;
import com.synapse.backend.entity.User;
import com.synapse.backend.exception.DeckNotFoundException;
import com.synapse.backend.exception.FlashcardNotFoundException;
import com.synapse.backend.service.FlashcardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FlashcardController.class)
public class FlashcardControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlashcardService flashcardService;

    @Test
    void createFlashcard_shouldReturn201AndFlashcardResponse() throws Exception {
        UUID flashcardId = UUID.randomUUID();
        UUID deckId = UUID.randomUUID();

        Deck deck = new Deck("Java", "Java Things", new User("test@example.com"));
        Flashcard flashcard = new Flashcard("Question", "Answer", deck);

        Field idField = Flashcard.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(flashcard, flashcardId);

        when(flashcardService.createFlashcard("Question", "Answer", deckId)).thenReturn(flashcard);

        mockMvc.perform(post("/api/flashcards").
                contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "question": "Question",
                            "answer": "Answer",
                            "deckId" :"%s"
                        }
                        """.formatted(deckId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(flashcardId.toString()))
                .andExpect(jsonPath("$.question").value("Question"))
                .andExpect(jsonPath("$.answer").value("Answer"));
    }

    @Test
    void createFlashcard_shouldReturn404WhenDeckDoesNotExist() throws Exception {
        UUID deckId = UUID.randomUUID();

        when(flashcardService.createFlashcard("Question", "Answer", deckId)).thenThrow(new DeckNotFoundException("Deck not found"));

        mockMvc.perform(post("/api/flashcards")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "question": "Question",
                            "answer": "Answer",
                            "deckId" :"%s"
                        }
                        """.formatted(deckId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Deck not found"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void createFlashcard_shouldReturn400WhenQuestionIsEmpty() throws Exception {
        mockMvc.perform(post("/api/flashcards")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "question": "",
                            "answer": "some answer",
                            "deckId: "%s"
                        }
                        """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest());

        verify(flashcardService, never()).createFlashcard(anyString(), anyString(), any(UUID.class));
    }

    @Test
    void createFlashcard_shouldReturn400WhenAnswerIsEmpty() throws Exception {
        mockMvc.perform(post("/api/flashcards")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "question": "some question",
                            "answer": "",
                            "deckId:" "%s"
                        }
                        """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest());

        verify(flashcardService, never()).createFlashcard(anyString(), anyString(), any(UUID.class));
    }

    @Test
    void getFlashcard_shouldReturn200AndFlashcardResponse() throws Exception {
        UUID flashcardId = UUID.randomUUID();

        Deck deck = new Deck("Java", "Java Things", new User("test@example.com"));
        Flashcard flashcard = new Flashcard("Question", "Answer", deck);

        Field idField = Flashcard.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(flashcard, flashcardId);

        when(flashcardService.findFlashcard(flashcardId)).thenReturn(flashcard);

        mockMvc.perform(get("/api/flashcards/%s".formatted(flashcardId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(flashcardId.toString()))
                .andExpect(jsonPath("$.question").value("Question"))
                .andExpect(jsonPath("$.answer").value("Answer"));
    }

    @Test
    void getFlashcard_shouldReturn404WhenItDoesNotExist() throws Exception {
        UUID flashcardId = UUID.randomUUID();

        when(flashcardService.findFlashcard(flashcardId)).thenThrow(new FlashcardNotFoundException("Flashcard not found"));

        mockMvc.perform(get("/api/flashcards/%s".formatted(flashcardId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Flashcard not found"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getDeckFlashcards_shouldReturn200AndFlashcardList() throws Exception {
        UUID flashcardId1 = UUID.randomUUID();
        UUID flashcardId2 = UUID.randomUUID();
        UUID deckId = UUID.randomUUID();

        List<FlashcardDTO.FlashcardResponse> flashcards = List.of(
                new FlashcardDTO.FlashcardResponse(flashcardId1, "Q1", "A1"),
                new FlashcardDTO.FlashcardResponse(flashcardId2, "Q2", "A2")
        );

        when(flashcardService.findByDeckId(deckId)).thenReturn(flashcards);

        mockMvc.perform(get("/api/decks/%s/flashcards".formatted(deckId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(flashcardId1.toString()))
                .andExpect(jsonPath("$[0].question").value("Q1"))
                .andExpect(jsonPath("$[0].answer").value("A1"))
                .andExpect(jsonPath("$[1].id").value(flashcardId2.toString()))
                .andExpect(jsonPath("$[1].question").value("Q2"))
                .andExpect(jsonPath("$[1].answer").value("A2"));
    }

    @Test
    void getDeckFlashcards_shouldReturn404WhenDeckDoesNotExist() throws Exception {
        UUID deckId = UUID.randomUUID();

        when(flashcardService.findByDeckId(deckId)).thenThrow(new DeckNotFoundException("Deck not found"));

        mockMvc.perform(get("/api/decks/%s/flashcards".formatted(deckId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Deck not found"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getDeckFlashcards_shouldReturn200AndEmptyList() throws Exception {
        UUID deckId = UUID.randomUUID();
        List<FlashcardDTO.FlashcardResponse> flashcards = List.of();

        when(flashcardService.findByDeckId(deckId)).thenReturn(flashcards);

        mockMvc.perform(get("/api/decks/%s/flashcards".formatted(deckId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
