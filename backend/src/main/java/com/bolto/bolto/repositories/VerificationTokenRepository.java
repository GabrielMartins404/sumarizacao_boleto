package com.bolto.bolto.repositories;

import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.domain.usuario.verificationToken.TokenTipo;
import com.bolto.bolto.domain.usuario.verificationToken.VerificationToken;

import jakarta.transaction.Transactional;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByToken(String token);

    @Transactional
    @Modifying // Necessário para operações de delete ou update
    void deleteByUsuarioAndTipo(Usuario usuario, TokenTipo tipo);
}
