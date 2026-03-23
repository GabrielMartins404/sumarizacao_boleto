package com.bolto.bolto.security; // Ou um pacote de sua preferência para segurança

import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomPermissionService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true) // Necessário para carregar o laboratório da reserva (lazy)
    public boolean podeSeAlterar(Authentication authentication, Long usuarioId) {
        // 1. Obter o usuário logado
        String userEmail = authentication.getName();
        Usuario usuario = usuarioRepository.findByEmail(userEmail).orElse(null);

        if (usuario == null) {
            return false; // Usuário não encontrado
        }

        Usuario usuarioLocalizado = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuarioLocalizado == null) {
            return false;
        }

        // 4. Verificar se o usuário gerencia o laboratório da reserva
        boolean alteraReserva = usuarioLocalizado.equals(usuario);

        // 5. A permissão final é concedida apenas se ele tiver o perfil E gerenciar o lab
        return alteraReserva;
    }
}