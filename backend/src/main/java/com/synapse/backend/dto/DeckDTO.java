package com.synapse.backend.dto;

import java.util.UUID;

public class DeckDTO {
    public record DeckRequest(String name, String description, UUID userId) {}
    public record DeckResponse(UUID id, String name, String description) {}
}
