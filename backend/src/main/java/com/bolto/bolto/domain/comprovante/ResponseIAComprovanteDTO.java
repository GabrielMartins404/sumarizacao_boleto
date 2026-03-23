package com.bolto.bolto.domain.comprovante;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ResponseIAComprovanteDTO(
                String nomePagador,
                Float valorPago,
                Float valorOriginal,
                LocalDate dataPagamento,
                LocalDate dataVencimento,
                String codigoBarras,
                String nomeBeneficiario,
                String cnpjBeneficiario) {
}
