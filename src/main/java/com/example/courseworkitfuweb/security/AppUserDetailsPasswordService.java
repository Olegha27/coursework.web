package com.example.courseworkitfuweb.security;

import com.example.courseworkitfuweb.model.User;
import com.example.courseworkitfuweb.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsPasswordService implements UserDetailsPasswordService {
    private final UserRepository userRepository;

    public AppUserDetailsPasswordService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails updatePassword(UserDetails user, String newPassword) {
        User entity = userRepository.findByUsername(user.getUsername()).orElseThrow();
        entity.setPassword(newPassword);
        userRepository.save(entity);

        return org.springframework.security.core.userdetails.User
                .withUserDetails(user)
                .password(newPassword)
                .build();
    }
}
