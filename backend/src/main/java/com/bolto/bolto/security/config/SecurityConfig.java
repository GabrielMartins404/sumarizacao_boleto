package com.bolto.bolto.security.config;

import com.bolto.bolto.security.config.jwt.JwtAuthenticationFilter; // Supondo que você tenha este filtro
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Habilitando segurança por método (do Código 2)
@RequiredArgsConstructor // Usando Lombok para injeção via construtor (melhor prática)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final InternalApiAuthFilter internalApiAuthFilter;
    @Value("${app.frontend.url}")
    private String FRONTEND_URL; // URL do frontend (configurável por propriedades)

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver exceptionResolver;

    // Endpoints públicos que não exigem autenticação
    private static final String[] PUBLIC_MATCHERS = {
        "/auth/**",
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/swagger-ui.html"
        // Adicione outras rotas públicas aqui, se necessário
    };

    @Bean
    public AuthenticationEntryPoint customAuthenticationEntryPoint() {
        return (request, response, authException) -> 
            // Delega a exceção de autenticação (401) para o handler global
            this.exceptionResolver.resolveException(request, response, null, authException);
    }

    @Bean
    public AccessDeniedHandler customAccessDeniedHandler() {
        return (request, response, accessDeniedException) ->
            // Delega a exceção de acesso negado (403) para o handler global
            this.exceptionResolver.resolveException(request, response, null, accessDeniedException);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            // Habilita CORS usando a configuração definida no bean mais abaixo (do Código 2)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
            // Desabilita CSRF, pois estamos usando uma API stateless com JWT (comum a ambos)
            .csrf(AbstractHttpConfigurer::disable)
            
            // Define a política de gerenciamento de sessão como STATELESS (do Código 2)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(customAuthenticationEntryPoint()) // Usa nosso handler de 401
                .accessDeniedHandler(customAccessDeniedHandler())           // Usa nosso handler de 403
            )
            
            // Configura as regras de autorização para os endpoints HTTP
            .authorizeHttpRequests(authorize -> authorize
                //As rotas internas exigem a role SYSTEM
                .requestMatchers("/internal/**").hasRole("SYSTEM")
                // Permite requisições OPTIONS (usadas para pre-flight do CORS)
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                //Permite requisições POST para a rota /api/public/sumarizar, o qual abrigará os testes dos usuários
                .requestMatchers(HttpMethod.POST, "/api/public/sumarizar").permitAll()
                // Permite acesso aos endpoints públicos definidos acima
                .requestMatchers(PUBLIC_MATCHERS).permitAll()
                // Permite a criação de usuários sem autenticação
                .requestMatchers(HttpMethod.POST, "/usuario/").permitAll() 
                // Exige autenticação para todas as outras requisições
                .anyRequest().authenticated()
            )
            // Adiciona o filtro de autenticação interna antes do filtro padrão do Spring Security
            .addFilterBefore(internalApiAuthFilter, UsernamePasswordAuthenticationFilter.class)
            // Adiciona o filtro JWT antes do filtro padrão do Spring Security
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            
            .build();
    }

    @Bean
    // Expõe o AuthenticationManager da forma moderna (do Código 1)
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    // Define o encoder de senhas (comum a ambos)
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    // Configuração de CORS robusta e pronta para produção (do Código 2)
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Defina as origens permitidas. Para produção, use seus domínios específicos.
        // Ex: "http://localhost:3000", "https://meu-app.com"
        // Você pode carregar isso de application.properties como no Código 2.
        configuration.setAllowedOrigins(List.of(FRONTEND_URL));
        
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true); // Se você usa cookies ou sessões
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}