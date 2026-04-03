package com.example.courseworkitfuweb.security;

import com.example.courseworkitfuweb.service.PasswordUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

public class LegacyPasswordEncoder implements PasswordEncoder {
    @Override
    public String encode(CharSequence rawPassword) {
        return PasswordUtils.hashPassword(rawPassword.toString());
    }

    @Override
    public boolean matches(CharSequence rawPassword, String storedPassword) {
        return PasswordUtils.checkPassword(rawPassword.toString(), storedPassword);
    }

    @Override
    public boolean upgradeEncoding(String storedPassword) {
        return storedPassword != null && !PasswordUtils.isBcryptHash(storedPassword);
    }
}
