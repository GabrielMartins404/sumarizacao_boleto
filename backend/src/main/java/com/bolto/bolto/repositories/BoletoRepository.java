package com.bolto.bolto.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bolto.bolto.domain.boleto.Boleto;
import com.bolto.bolto.domain.boleto.StatusPagamento;
import com.bolto.bolto.domain.usuario.Usuario;

public interface BoletoRepository extends JpaRepository<Boleto, UUID> {
    Page<Boleto> findByDocumentoUsuario(Usuario usuario, Pageable pageable);

    // @Query("""
    // SELECT b
    // FROM Boleto b
    // JOIN b.documento d
    // WHERE d.usuario = :usuario
    // """)
    // Page<Boleto> buscarPorUsuario(@Param("usuario") Usuario usuario, Pageable
    // pageable);

    Boolean existsByCodigoBarrasAndDocumentoUsuarioAndValorBoletoAndNomeBeneficiario(String codigoBarras,
            Usuario usuario,
            Float valorBoleto, String nomeBeneficiario);

    List<Boleto> findAllByCodigoBarrasAndDocumentoUsuarioAndStatusPagamento(String codigoBarras, Usuario usuario, StatusPagamento statusPagamento);
}
