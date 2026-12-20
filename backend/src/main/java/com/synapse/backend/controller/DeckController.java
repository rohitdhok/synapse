package com.synapse.backend.controller;

import com.synapse.backend.dto.DeckDTO;
import com.synapse.backend.entity.Deck;
import com.synapse.backend.service.DeckService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class DeckController {
    private final DeckService deckService;

    public DeckController(DeckService deckService) {
        this.deckService = deckService;
    }

    @PostMapping("/decks")
    @ResponseStatus(HttpStatus.CREATED)
    public DeckDTO.DeckResponse createDeck(@Valid @RequestBody DeckDTO.DeckRequest request) {
        Deck deck = deckService.createDeck(request.name(), request.description(), request.userId());

        return new DeckDTO.DeckResponse(deck.getId(), deck.getName(), deck.getDescription());
    }

    @GetMapping("/decks/{id}")
    public DeckDTO.DeckResponse findDeck(@PathVariable UUID id) {
        Deck deck = deckService.findDeck(id);

        return new DeckDTO.DeckResponse(deck.getId(), deck.getName(), deck.getDescription());
    }

    @GetMapping("/users/{userId}/decks")
    public List<DeckDTO.DeckResponse> findByUserId(@PathVariable UUID userId) {
        return deckService.findByUserId(userId);
    }
}
