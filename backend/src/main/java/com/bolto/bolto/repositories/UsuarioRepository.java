package com.bolto.bolto.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bolto.bolto.domain.usuario.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    List<Usuario> findByIsAtivo(Boolean isAtivo);
    //Optional<Usuario> findByMatricula(String matricula);
    Optional<Usuario> findByEmail(String email);
}
