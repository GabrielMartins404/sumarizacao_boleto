package com.bolto.bolto.security.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class InternalApiAuthFilter extends OncePerRequestFilter {

    @Value("${security.api.key}")
    private String internalApiKey; // A senha do properties

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Verifica se a requisição é para a área interna
        String path = request.getRequestURI();
        if (!path.startsWith("/internal/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Pega o token que veio no cabeçalho (Header)
        // Vamos chamar o cabeçalho de "API-KEY"
        String requestToken = request.getHeader("API-KEY");

        // 3. Compara se a senha bate
        if (requestToken != null && requestToken.equals(internalApiKey)) {
            // Se bateu, cria uma autenticação "SISTEMA" e coloca no contexto
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    "system-worker", 
                    null, 
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_SYSTEM"))
            );
            
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        filterChain.doFilter(request, response);
    }
}