package com.example.courseworkitfuweb;

import com.example.courseworkitfuweb.model.User;
import com.example.courseworkitfuweb.repository.UserRepository;
import com.example.courseworkitfuweb.service.PasswordUtils;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class PasswordMigrator {
    private final UserRepository userRepository;

    public PasswordMigrator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void migrate() {
        // Run once, then delete this file or comment out @PostConstruct
        System.out.println("=== STARTING PASSWORD MIGRATION ===");

        int migrated = 0;
        for (User user : userRepository.findAll()) {
            if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
                String plainPassword = user.getPassword();
                String hashedPassword = PasswordUtils.hashPassword(plainPassword);
                user.setPassword(hashedPassword);
                userRepository.save(user);
                migrated++;
                System.out.println("Migrated: " + user.getUsername());
            }
        }

        System.out.println("=== MIGRATION COMPLETE: " + migrated + " users ===");
    }
}
