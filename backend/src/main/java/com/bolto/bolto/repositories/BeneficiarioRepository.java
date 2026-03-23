package com.bolto.bolto.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bolto.bolto.domain.beneficiario.Beneficiario;
import com.bolto.bolto.domain.usuario.Usuario;

public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Long> {
    Page<Beneficiario> findByUsuario(Usuario usuario, Pageable pageable);
    Boolean existsByCpfCnpjAndUsuario(String cpfCnpj, Usuario usuario);
    Beneficiario findByCpfCnpjAndUsuario(String cpfCnpj, Usuario usuario);
}
