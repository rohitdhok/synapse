package com.synapse.backend.service;

import com.synapse.backend.entity.User;
import com.synapse.backend.exception.EmailAlreadyRegisteredException;
import com.synapse.backend.exception.UserNotFoundException;
import com.synapse.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(String email) {
        Optional<User> user = findByEmail(email);

        if (user.isPresent()) {
            throw new EmailAlreadyRegisteredException("Email is already registered.");
        }

        User newUser = new User(email);
        return userRepository.save(newUser);
    }

    public User findUser(UUID userId) {
        Optional<User> user = userRepository.findById(userId);

        if (user.isEmpty()) {
            throw new UserNotFoundException("User not found");
        }

        return user.get();
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
