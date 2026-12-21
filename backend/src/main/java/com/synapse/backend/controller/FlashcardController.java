package com.synapse.backend.controller;

import com.synapse.backend.dto.FlashcardDTO;
import com.synapse.backend.entity.Flashcard;
import com.synapse.backend.service.FlashcardService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class FlashcardController {
    private final FlashcardService flashcardService;

    public FlashcardController(FlashcardService flashcardService) {
        this.flashcardService = flashcardService;
    }

    @PostMapping("/flashcards")
    @ResponseStatus(HttpStatus.CREATED)
    public FlashcardDTO.FlashcardResponse createFlashcard(@Valid @RequestBody FlashcardDTO.FlashcardRequest request) {
        Flashcard flashcard = flashcardService.createFlashcard(request.question(), request.answer(), request.deckId());
        return new FlashcardDTO.FlashcardResponse(flashcard.getId(), flashcard.getQuestion(), flashcard.getAnswer());
    }

    @GetMapping("/flashcards/{flashcardId}")
    public FlashcardDTO.FlashcardResponse findFlashcard(@PathVariable UUID flashcardId) {
        Flashcard flashcard =  flashcardService.findFlashcard(flashcardId);

        return new FlashcardDTO.FlashcardResponse(flashcard.getId(), flashcard.getQuestion(), flashcard.getAnswer());
    }

    @GetMapping("/decks/{deckId}/flashcards")
    public List<FlashcardDTO.FlashcardResponse> findByDeckId(@PathVariable UUID deckId) {
        return flashcardService.findByDeckId(deckId);
    }
}
