package com.example.courseworkitfuweb.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    private final LoginSuccessHandler loginSuccessHandler;
    private final AppUserDetailsService appUserDetailsService;
    private final AppUserDetailsPasswordService passwordService;

    public SecurityConfig(LoginSuccessHandler loginSuccessHandler,
                          AppUserDetailsService appUserDetailsService,
                          AppUserDetailsPasswordService passwordService) {
        this.loginSuccessHandler = loginSuccessHandler;
        this.appUserDetailsService = appUserDetailsService;
        this.passwordService = passwordService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/login", "/register/**").permitAll()
                        .requestMatchers("/customer/**").hasRole("CLIENT")
                        .requestMatchers("/driver/**").hasRole("DRIVER")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(loginSuccessHandler)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .rememberMe(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new LegacyPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(appUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        provider.setUserDetailsPasswordService(passwordService);
        return provider;
    }
}
