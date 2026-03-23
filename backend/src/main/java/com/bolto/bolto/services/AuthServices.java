package com.bolto.bolto.services;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bolto.bolto.domain.usuario.RequestLoginDTO;
import com.bolto.bolto.domain.usuario.ResponseLoginDTO;
import com.bolto.bolto.domain.usuario.ResponseUsuarioAuthDTO;
import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.domain.usuario.verificationToken.TokenTipo;
import com.bolto.bolto.domain.usuario.verificationToken.VerificationToken;
import com.bolto.bolto.repositories.UsuarioRepository;
import com.bolto.bolto.repositories.VerificationTokenRepository;
import com.bolto.bolto.security.config.jwt.JwtUtil;
import com.bolto.bolto.security.service.UserDetailsServiceImpl;
import com.bolto.bolto.services.events.notificacoes.records.RecuperacaoSenhaSolicitadaEvent;
import com.bolto.bolto.services.exceptions.BusinessRuleException;
import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
// DTOs para requisição e resposta de login

@Service
@RequiredArgsConstructor
public class AuthServices {
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;
    private final VerificationTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${google.client.id}")
    private String googleClientId;

    public ResponseLoginDTO autenticar(RequestLoginDTO loginRequest) {
        // 1. Tenta autenticar
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.senha()));

        // 2. Se chegou aqui, é sucesso. Gera o token usando o Principal retornado
        final UserDetails userDetails = (UserDetails) auth.getPrincipal();
        final String token = jwtUtil.generateToken(userDetails);

        return ResponseLoginDTO.returnToken(token);
    }

    @Transactional
    public String verificarEmail(String tokenString) {
        VerificationToken token = tokenRepository.findByToken(tokenString)
                .orElseThrow(() -> new BusinessRuleException("Token inválido ou expirado."));

        if (token.getExpiraEm().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("Token expirado.");
        }

        Usuario usuario = token.getUsuario();
        usuario.setIsVerificado(true);
        usuarioRepository.save(usuario);

        tokenRepository.delete(token);

        return "E-mail verificado com sucesso! Você já pode fazer o login.";
    }

    @Transactional
    public String solicitarResetSenha(String email) {

        // PASSO DE SEGURANÇA: Não confirme se o e-mail existe.
        // Apenas busque o usuário. Se ele existir, envie o e-mail.
        usuarioRepository.findByEmail(email).ifPresent(usuario -> {
            String tokenString = UUID.randomUUID().toString();
            VerificationToken token = new VerificationToken(
                    tokenString,
                    usuario,
                    TokenTipo.PASSWORD_RESET,
                    60 // Expira em 1 hora
            );
            tokenRepository.save(token);
            // emailService.enviarEmailResetSenha(usuario.getEmail(), tokenString);
            this.eventPublisher.publishEvent(new RecuperacaoSenhaSolicitadaEvent(usuario.getEmail(), tokenString));
        });

        // Sempre retorne 200 OK para evitar "enumeração de usuários"
        return "Se um usuário com este e-mail estiver cadastrado, um link de recuperação será enviado.";
    }

    @Transactional
    public String resetarSenha(String tokenString, String novaSenha) {

        VerificationToken token = tokenRepository.findByToken(tokenString)
                .orElseThrow(() -> new BusinessRuleException("Token inválido ou expirado."));

        if (token.getExpiraEm().isBefore(LocalDateTime.now()) || token.getTipo() != TokenTipo.PASSWORD_RESET) {
            throw new BusinessRuleException("Token inválido ou expirado.");
        }

        Usuario usuario = token.getUsuario();
        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);

        tokenRepository.delete(token);

        return "Senha atualizada com sucesso.";
    }

    public ResponseUsuarioAuthDTO getAuthenticatedUser(Authentication authentication) {
        // Se a requisição chegou até aqui, o token JÁ É VÁLIDO.

        // 1. O Spring injeta o objeto 'Authentication' que o JwtAuthenticationFilter
        // criou.
        // O "Principal" dentro dele é o nosso objeto UserDetails.
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // 2. Pegamos o email (que é o nosso 'username' no Spring Security)
        String userEmail = userDetails.getUsername();

        // 3. Buscamos a entidade completa do usuário no banco
        Usuario usuario = usuarioRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o email: " + userEmail));

        // 4. Retornamos o DTO de resposta com os dados do usuário e um 200 OK.
        return ResponseUsuarioAuthDTO.fromEntity(usuario);
    }

    @Transactional
    public ResponseLoginDTO autenticarUsuarioGoogle(String tokenDoGoogle) {
        try {
            // Configura o Verificador
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(),
                    new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            // Verifica a assinatura (Isso garante que o token não foi falsificado)
            GoogleIdToken idToken = verifier.verify(tokenDoGoogle);

            if (idToken == null) {
                throw new IllegalArgumentException("Token do Google inválido.");
            }

            // Extrai dados do usuário
            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String nome = (String) payload.get("name");
            // String fotoUrl = (String) payload.get("picture");

            // Lógica de "Cadastro Silencioso"
            Usuario usuario = usuarioRepository.findByEmail(email).orElseGet(() -> {
                // Se não existe, CRIA AGORA
                Usuario novo = new Usuario();
                novo.prepararCadastroGoogle(email, nome);
                return usuarioRepository.save(novo);
            });

            UserDetails userDetails = UserDetailsServiceImpl.fromEntity(usuario);

            // Gera o meu token (JWT) para o usuário navegar no sistema
            return ResponseLoginDTO.returnToken(jwtUtil.generateToken(userDetails));

        } catch (Exception e) {
            throw new RuntimeException("Erro ao validar login com Google: " + e.getMessage());
        }
    }
}
