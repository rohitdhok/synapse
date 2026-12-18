package com.synapse.backend.service;

import com.synapse.backend.dto.FlashcardDTO;
import com.synapse.backend.entity.Deck;
import com.synapse.backend.entity.Flashcard;
import com.synapse.backend.exception.FlashcardNotFoundException;
import com.synapse.backend.repository.FlashcardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class FlashcardService {
    private final FlashcardRepository flashcardRepository;
    private final DeckService deckService;

    public FlashcardService(FlashcardRepository flashcardRepository, DeckService deckService) {
        this.flashcardRepository = flashcardRepository;
        this.deckService = deckService;
    }

    @Transactional
    public Flashcard createFlashcard(String question, String answer, UUID deckId) {
        Deck deck = deckService.findDeck(deckId);
        Flashcard flashcard = new Flashcard(question, answer, deck);
        return flashcardRepository.save(flashcard);
    }

    public Flashcard findFlashcard(UUID flashcardId) {
        Optional<Flashcard> flashcard = flashcardRepository.findById(flashcardId);

        if (flashcard.isEmpty()) {
            throw new FlashcardNotFoundException("Flashcard not found");
        }

        return flashcard.get();
    }

    public List<FlashcardDTO.FlashcardResponse> findByDeckId(UUID deckId) {
        deckService.findDeck(deckId);

        return flashcardRepository.findByDeckId(deckId)
                .stream()
                .map(flashcard -> new FlashcardDTO.FlashcardResponse(
                        flashcard.getId(),
                        flashcard.getQuestion(),
                        flashcard.getAnswer()
                ))
                .toList();
    }
}
