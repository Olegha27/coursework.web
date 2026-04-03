package com.example.courseworkitfuweb.service;

import com.example.courseworkitfuweb.model.Client;
import com.example.courseworkitfuweb.model.Driver;
import com.example.courseworkitfuweb.model.Restaurant;
import com.example.courseworkitfuweb.model.User;
import com.example.courseworkitfuweb.model.Admin;
import com.example.courseworkitfuweb.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("No authenticated user found.");
        }
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found in database."));
    }

    public Client getCurrentClient() {
        User user = getCurrentUser();
        if (!(user instanceof Client client)) {
            throw new IllegalStateException("Current user is not a client.");
        }
        return client;
    }

    public Driver getCurrentDriver() {
        User user = getCurrentUser();
        if (!(user instanceof Driver driver)) {
            throw new IllegalStateException("Current user is not a driver.");
        }
        return driver;
    }

    public Restaurant getCurrentRestaurant() {
        User user = getCurrentUser();
        if (!(user instanceof Restaurant restaurant)) {
            throw new IllegalStateException("Current user is not a restaurant.");
        }
        return restaurant;
    }

    public Admin getCurrentAdmin() {
        User user = getCurrentUser();
        if (!(user instanceof Admin admin)) {
            throw new IllegalStateException("Current user is not an admin.");
        }
        return admin;
    }
}
