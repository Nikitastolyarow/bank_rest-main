package com.example.bankcards.security;

import com.example.bankcards.entity.User;
import com.example.bankcards.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Фильтр для обработки JWT-токенов в запросах.
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final AuthService authService;


    public JwtAuthenticationFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String token = request.getHeader("Authorization");
        log.debug("[ФИЛЬТР JWT] Обработка токена из заголовка Authorization");

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            log.debug("[ФИЛЬТР JWT] Токен успешно извлечен");
        }

        if (token != null && !token.isEmpty()) {
            Optional<User> userOptional = authService.getUserByToken(token);
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                var authorities = user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName()))
                        .collect(Collectors.toList());
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(user, null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("[ФИЛЬТР JWT] Пользователь успешно аутентифицирован: {}", user.getUsername());
            } else {
                log.warn("[ФИЛЬТР JWT] Неверный токен");
            }
        }

        filterChain.doFilter(request, response);
    }
}