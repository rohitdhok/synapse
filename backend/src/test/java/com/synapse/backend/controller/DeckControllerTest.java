package com.synapse.backend.controller;

import com.synapse.backend.dto.DeckDTO;
import com.synapse.backend.entity.Deck;
import com.synapse.backend.entity.User;
import com.synapse.backend.exception.DeckNotFoundException;
import com.synapse.backend.exception.UserNotFoundException;
import com.synapse.backend.service.DeckService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeckController.class)
public class DeckControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeckService deckService;

    @Test
    void createDeck_shouldReturn201AndDeckResponse() throws Exception {
        UUID deckId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        User user = new User("test@example.com");
        Deck deck = new Deck("Java", "Java Things", user);

        Field idField = Deck.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(deck, deckId);

        when(deckService.createDeck("Java", "Java Things", userId)).thenReturn(deck);

        mockMvc.perform(post("/api/decks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Java",
                            "description": "Java Things",
                            "userId": "%s"
                        }
                        """.formatted(userId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(deckId.toString()))
                .andExpect(jsonPath("$.name").value("Java"))
                .andExpect(jsonPath("$.description").value("Java Things"));
    }

    @Test
    void createDeck_shouldReturn400WhenDeckNameIsEmpty() throws Exception {
        mockMvc.perform(post("/api/decks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "",
                            "description": "blah blah blah",
                            "userId" : "%s"
                        }
                        """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest());

        verify(deckService, never()).createDeck(anyString(), anyString(), any(UUID.class));
    }

    @Test
    void getDeck_shouldReturn200AndDeckResponse() throws Exception {
        UUID deckId = UUID.randomUUID();
        Deck deck = new Deck("Java", "Java Things", new User("test@example.com"));

        Field idField = Deck.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(deck, deckId);

        when(deckService.findDeck(deckId)).thenReturn(deck);

        mockMvc.perform(get("/api/decks/%s".formatted(deckId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(deckId.toString()))
                .andExpect(jsonPath("$.name").value("Java"))
                .andExpect(jsonPath("$.description").value("Java Things"));
    }

    @Test
    void getDeck_shouldReturn404WhenDeckDoesNotExist() throws Exception {
        UUID deckId = UUID.randomUUID();

        when(deckService.findDeck(deckId)).thenThrow(new DeckNotFoundException("Deck not found."));

        mockMvc.perform(get("/api/decks/%s".formatted(deckId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Deck not found."))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getUserDecks_shouldReturn200AndDeckList() throws Exception {
        UUID deckId1 = UUID.randomUUID();
        UUID deckId2 = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        List<DeckDTO.DeckResponse> decks = List.of(
                new DeckDTO.DeckResponse(deckId1, "Java", "Java Things"),
                new DeckDTO.DeckResponse(deckId2, "Python", "Python Things")
        );

        when(deckService.findByUserId(userId)).thenReturn(decks);

        mockMvc.perform(get("/api/users/%s/decks".formatted(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(deckId1.toString()))
                .andExpect(jsonPath("$[0].name").value("Java"))
                .andExpect(jsonPath("$[0].description").value("Java Things"))
                .andExpect(jsonPath("$[1].id").value(deckId2.toString()))
                .andExpect(jsonPath("$[1].name").value("Python"))
                .andExpect(jsonPath("$[1].description").value("Python Things"));
    }

    @Test
    void getUserDecks_shouldReturn404WhenUserDoesNotExist() throws Exception {
        UUID userId = UUID.randomUUID();

        when(deckService.findByUserId(userId)).thenThrow(new UserNotFoundException("User not found."));

        mockMvc.perform(get("/api/users/%s/decks".formatted(userId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found."))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getUserDecks_shouldReturn200AndEmptyList() throws Exception {
        UUID userId = UUID.randomUUID();
        List<DeckDTO.DeckResponse> decks = List.of();

        when(deckService.findByUserId(userId)).thenReturn(decks);

        mockMvc.perform(get("/api/users/%s/decks".formatted(userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
