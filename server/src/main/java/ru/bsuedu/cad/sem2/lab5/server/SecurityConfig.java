package ru.bsuedu.cad.sem2.lab5.server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity   // ВАЖНО: включает @PreAuthorize
public class SecurityConfig {

    /**
     * Нужен для DataInitializer
     * Пароли в БД хранятся в BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Основная конфигурация безопасности
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF отключаем — у нас Swing-клиент, не браузер
            .csrf(csrf -> csrf.disable())

            // Все HTTP-запросы требуют аутентификацию
            // РОЛИ проверяются через @PreAuthorize в контроллерах
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()
            )

            // Basic Auth (username:password)
            .httpBasic(basic -> {});

        return http.build();
    }
}
