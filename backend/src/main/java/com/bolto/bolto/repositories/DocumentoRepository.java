package com.bolto.bolto.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bolto.bolto.domain.documento.Documento;

public interface DocumentoRepository extends JpaRepository<Documento, UUID> {

}
