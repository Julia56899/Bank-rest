package com.example.bankrest.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component  // чтобы Spring знал про этот фильтр
public class JwtFilter extends OncePerRequestFilter {  // срабатывает на каждый запрос

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // берем заголовок Authorization
        String header = request.getHeader("Authorization");

        // проверяем: есть ли заголовок и начинается ли с "Bearer "
        if (header != null && header.startsWith("Bearer ")) {
            // отрезаем "Bearer " и берем токен
            String token = header.substring(7);

            // проверяем токен
            if (jwtUtil.isTokenValid(token)) {
                // получаем email из токена
                String email = jwtUtil.getEmailFromToken(token);

                // говорим Spring Security: "этот пользователь авторизован"
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(email, null, null);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        // передаем запрос дальше
        filterChain.doFilter(request, response);
    }
}