package com.synapse.backend.service;

import com.synapse.backend.dto.DeckDTO;
import com.synapse.backend.entity.Deck;
import com.synapse.backend.entity.User;
import com.synapse.backend.exception.DeckNotFoundException;
import com.synapse.backend.repository.DeckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DeckService {
    private final DeckRepository deckRepository;
    private final UserService userService;

    public DeckService(DeckRepository deckRepository, UserService userService) {
        this.deckRepository = deckRepository;
        this.userService = userService;
    }

    @Transactional
    public Deck createDeck(String name, String description, UUID userId) {
        User user = userService.findUser(userId);
        return deckRepository.save(new Deck(name, description, user));
    }

    public Deck findDeck(UUID id) {
        Optional<Deck> deck = deckRepository.findById(id);

        if (deck.isEmpty()) {
            throw new DeckNotFoundException("Deck not found");
        }

        return deck.get();
    }

    public List<DeckDTO.DeckResponse> findByUserId(UUID userId) {
        userService.findUser(userId);
        return deckRepository.findByUserId(userId)
                .stream()
                .map(deck -> new DeckDTO.DeckResponse(
                        deck.getId(),
                        deck.getName(),
                        deck.getDescription()
                ))
                .toList();
    }
}
