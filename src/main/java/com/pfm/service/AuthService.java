package com.pfm.service;

import com.pfm.model.RegularUser;
import com.pfm.model.User;
import com.pfm.repository.Repository;
import com.pfm.util.PasswordUtils;

import java.util.Optional;

public class AuthService {
    private final Repository<User> userRepository;
    private User currentUser;

    public AuthService(Repository<User> userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String password) throws Exception {
        // Check if user exists
        Optional<User> existing = userRepository.findAll().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();

        if (existing.isPresent()) {
            throw new Exception("Username already exists");
        }

        String hash = PasswordUtils.hashPassword(password);
        User newUser = new RegularUser(username, hash);
        userRepository.save(newUser);
        return newUser;
    }

    public User login(String username, String password) throws Exception {
        Optional<User> userOpt = userRepository.findAll().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();

        if (userOpt.isEmpty()) {
            throw new Exception("User not found");
        }

        User user = userOpt.get();
        if (!PasswordUtils.verifyPassword(password, user.getPasswordHash())) {
            throw new Exception("Invalid password");
        }

        this.currentUser = user;
        return user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
