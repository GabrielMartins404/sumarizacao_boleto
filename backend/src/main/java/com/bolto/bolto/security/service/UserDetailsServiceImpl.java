package com.bolto.bolto.security.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.repositories.UsuarioRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

        private final UsuarioRepository usuarioRepository;

        @Override
        public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
                // 1. Busca o usuário
                Usuario usuario = usuarioRepository.findByEmail(email)
                                .orElseThrow(() -> new UsernameNotFoundException(
                                                "Usuário não encontrado com e-mail: " + email));

                // 2. Cria as autorizações/perfis
                List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                                new SimpleGrantedAuthority("ROLE_" + usuario.getPerfilUsuario().getDescricao()));

                // 3. Define a lógica de Habilitado (Enabled)
                // Se (Ativo E Verificado) então a conta está habilitada.
                // Se qualquer um for falso, 'isEnabled' será falso.
                boolean isEnabled = usuario.getIsAtivo() && usuario.getIsVerificado();

                // A flag 'isAccountNonLocked' pode ser usada para o admin bloquear a conta
                boolean isAccountNonLocked = usuario.getIsAtivo();

                // 4. Retorna o User. O Spring vai checar o 'isEnabled' logo após isso.
                return new User(
                                usuario.getEmail(),
                                usuario.getSenha(),
                                isEnabled, // <-- Se for false, Spring lança DisabledException
                                true, // accountNonExpired
                                true, // credentialsNonExpired
                                isAccountNonLocked, // accountNonLocked
                                authorities);
        }

        public static UserDetails fromEntity(Usuario usuario) {
                String roleName = usuario.getPerfilUsuario().getDescricao().startsWith("ROLE_")
                                ? usuario.getPerfilUsuario().getDescricao()
                                : "ROLE_" + usuario.getPerfilUsuario().getDescricao();

                return new User(
                                usuario.getEmail(),
                                "",
                                usuario.getIsAtivo() && usuario.getIsVerificado(),
                                true,
                                true,
                                true,
                                Collections.singletonList(new SimpleGrantedAuthority(roleName)));
        }
}
