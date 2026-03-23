package com.bolto.bolto.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bolto.bolto.domain.usuario.PerfisUsuario;
import com.bolto.bolto.domain.usuario.RequestCadastroUsuarioDTO;
import com.bolto.bolto.domain.usuario.RequestPromoverUsuario;
import com.bolto.bolto.domain.usuario.ResponseUsuarioDTO;
import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.domain.usuario.verificationToken.TokenTipo;
import com.bolto.bolto.domain.usuario.verificationToken.VerificationToken;
import com.bolto.bolto.repositories.UsuarioRepository;
import com.bolto.bolto.repositories.VerificationTokenRepository;
import com.bolto.bolto.services.events.notificacoes.records.UsuarioCadastradoEvent;
import com.bolto.bolto.services.exceptions.BusinessRuleException;
import com.bolto.bolto.services.exceptions.DuplicateResourceException;
import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.bolto.bolto.services.interfaces.IUsuarioServices;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioServices implements IUsuarioServices {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    private final VerificationTokenRepository tokenRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(readOnly = true)
    @PostAuthorize("hasRole('SUPER_ADMIN') or returnObject.getEmail() == authentication.principal.username")
    public Usuario buscarUsuarioPorId(@NonNull Long id) {
        Optional<Usuario> usuario = this.usuarioRepository.findById(id);
        return usuario
                .orElseThrow(() -> new ResourceNotFoundException("O Usuario com id: " + id + " não foi localizado"));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<ResponseUsuarioDTO> buscarUsuarios(Boolean isAtivo) {
        List<Usuario> result;
        if (isAtivo == null) {
            result = usuarioRepository.findAll();
        } else {
            result = usuarioRepository.findByIsAtivo(isAtivo);
        }
        return result.stream()
                .map(ResponseUsuarioDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public ResponseUsuarioDTO cadastrarUsuario(RequestCadastroUsuarioDTO dto) {
        if (this.usuarioRepository.findByEmail(dto.email()).isPresent()) {
            throw new DuplicateResourceException("O usuário já está cadastrado");
        } else {
            Usuario usuario = new Usuario();
            usuario.prepararCadastro(dto, passwordEncoder.encode(dto.senha()));
            Usuario usuarioSalvo = this.usuarioRepository.save(usuario);
            String tokenString = UUID.randomUUID().toString();
            VerificationToken token = new VerificationToken(
                    tokenString,
                    usuarioSalvo,
                    TokenTipo.EMAIL_VERIFICATION,
                    60 * 24 // Expira em 24 horas
            );
            tokenRepository.save(token);

            // emailService.enviarEmailVerificacao(usuarioSalvo.getEmail(), tokenString);
            this.eventPublisher.publishEvent(new UsuarioCadastradoEvent(usuarioSalvo.getEmail(), tokenString));
            return ResponseUsuarioDTO.fromEntity(usuarioSalvo);
        }
    }

    @Override
    @Transactional
    @PostAuthorize("hasRole('SUPER_ADMIN') or returnObject.getEmail() == authentication.principal.username")
    public void alterarSenha(Long id, String senhaAntiga, String senhaNova) {
        Usuario usuario = this.buscarUsuarioPorId(id);

        // Verificando se a senha antiga informada corresponde à do banco
        if (!passwordEncoder.matches(senhaAntiga, usuario.getSenha())) {
            throw new BusinessRuleException("A senha antiga está incorreta.");
        }

        usuario.setSenha(passwordEncoder.encode(senhaNova));
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void alterarPermissaoUsuario(RequestPromoverUsuario dto) {
        // Por segurança, o usuário de ID 1 não pode ser alterado
        if (dto.usuarioId() == 1) {
            throw new BusinessRuleException("O usuário selecionado não pode ser alterado.");
        }
        Usuario usuario = this.buscarUsuarioPorId(dto.usuarioId());
        usuario.setPerfilUsuario(PerfisUsuario.getPerfil(dto.perfilUsuario()));
        this.usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void alterarStatusAtivo(Long id) {
        if (id == 1) {
            throw new BusinessRuleException("O usuário selecionado não pode ser inativado.");
        }
        Usuario usuario = this.buscarUsuarioPorId(id);
        usuario.setIsAtivo(!usuario.getIsAtivo());
        this.usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void reenviarEmailVerificacao(String email) {

        // 1. Busca o usuário pelo e-mail
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);

        // 2. Ação SÓ é executada se o usuário existir E não estiver verificado
        if (usuarioOpt.isPresent() && !usuarioOpt.get().getIsVerificado()) {
            Usuario usuario = usuarioOpt.get();

            // 3. LIMPA tokens antigos
            // Usamos o novo método do repositório
            tokenRepository.deleteByUsuarioAndTipo(usuario, TokenTipo.EMAIL_VERIFICATION);

            // 4. CRIA um novo token de verificação
            String tokenString = UUID.randomUUID().toString();
            VerificationToken token = new VerificationToken(
                    tokenString,
                    usuario,
                    TokenTipo.EMAIL_VERIFICATION,
                    60 * 24 // 24 horas
            );
            tokenRepository.save(token);

            // 5. ENVIA o novo e-mail
            // emailService.enviarEmailVerificacao(usuario.getEmail(), tokenString);
            this.eventPublisher.publishEvent(new UsuarioCadastradoEvent(usuario.getEmail(), tokenString));
        }

        // 6. Se o usuário não existir, ou se ele já estiver verificado,
    }

    @Override
    public Usuario buscarUsuarioLogado() {
        // Pega o principal (o objeto UserDetails que criamos) do contexto de segurança
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        String username;
        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else {
            // Caso o principal seja apenas uma String (menos comum, mas possível)
            username = principal.toString();
        }

        // Usa o username (que é o email) para buscar a entidade JPA completa do banco
        return usuarioRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com o email: " + username));
    }
}
