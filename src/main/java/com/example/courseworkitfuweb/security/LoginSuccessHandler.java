package com.example.courseworkitfuweb.security;

import com.example.courseworkitfuweb.model.User;
import com.example.courseworkitfuweb.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {
    private final UserRepository userRepository;

    public LoginSuccessHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();

        if (!user.canUseWeb()) {
            request.getSession().setAttribute("error", "Administrators and restaurants must use the desktop application.");
            response.sendRedirect("/login?desktopOnly");
            return;
        }

        if ("CLIENT".equals(user.getRoleName())) {
            response.sendRedirect("/customer/restaurants");
            return;
        }

        if ("DRIVER".equals(user.getRoleName())) {
            response.sendRedirect("/driver/orders/available");
            return;
        }

        response.sendRedirect("/login");
    }
}
