package com.example.bankrest.config;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.example.bankrest.security.JwtFilter;

@Configuration  // говорим Spring: "это класс с настройками"
@EnableWebSecurity  // включаем Spring Security
public class SecurityConfig {


    @Autowired
    private JwtFilter jwtFilter;

    // этот метод создает цепочку фильтров безопасности
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // отключаем CSRF защиту (для REST API с JWT не нужна)
                .csrf(csrf -> csrf.disable())

                // настройка управления сессиями
                .sessionManagement(session -> session
                        // STATELESS = не создаем сессии на сервере, каждый запрос проверяем отдельно
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // настройка прав доступа к разным URL
                .authorizeHttpRequests(auth -> auth
                        // эти URL доступны всем без токена
                        .requestMatchers("auth/register", "auth/login").permitAll()

                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // эти URL только для ADMIN (проверит по роли)
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        // все остальные запросы требуют авторизации (нужен токен)
                        .anyRequest().authenticated()

                )

  .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();  // собираем всю конфигурацию
    }

    // создаем шифровальщик паролей
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();  // используем алгоритм BCrypt
    }
}