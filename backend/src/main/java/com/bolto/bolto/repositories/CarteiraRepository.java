package com.bolto.bolto.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bolto.bolto.domain.carteira.Carteira;
import com.bolto.bolto.domain.usuario.Usuario;

@Repository
public interface CarteiraRepository extends JpaRepository<Carteira, Long> {
    Carteira findByUsuario(Usuario usuario);
}
