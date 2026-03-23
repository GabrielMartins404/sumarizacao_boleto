package com.bolto.bolto.repositories;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bolto.bolto.domain.comprovante.Comprovante;
import com.bolto.bolto.domain.usuario.Usuario;

public interface ComprovanteRepository extends JpaRepository<Comprovante, UUID> {
    Page<Comprovante> findByDocumentoUsuario(Usuario usuario, Pageable pageable);

    // @Query("""
    // SELECT b
    // FROM Boleto b
    // JOIN b.documento d
    // WHERE d.usuario = :usuario
    // """)
    // Page<Boleto> buscarPorUsuario(@Param("usuario") Usuario usuario, Pageable
    // pageable);

    Boolean existsByCodigoBarrasAndDocumentoUsuarioAndValorPagoAndDataPagamentoAndDataVencimento(
            String codigoBarras,
            Usuario usuario,
            Float valorPago, 
            LocalDate dataPagamento, 
            LocalDate dataVencimento);
}
