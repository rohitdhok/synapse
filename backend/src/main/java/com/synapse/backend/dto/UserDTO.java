package com.synapse.backend.dto;

import java.util.UUID;

public class UserDTO {
    public record UserRequest(String email) {}
    public record UserResponse(UUID id, String email) {}
}
