package com.synapse.backend.controller;

import com.synapse.backend.dto.UserDTO;
import com.synapse.backend.entity.User;
import com.synapse.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO.UserResponse createUser(@Valid @RequestBody UserDTO.UserRequest request) {
        User user = userService.createUser(request.email());

        return new UserDTO.UserResponse(user.getId(), user.getEmail());
    }
}
