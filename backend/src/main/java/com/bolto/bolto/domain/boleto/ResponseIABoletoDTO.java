package com.bolto.bolto.domain.boleto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ResponseIABoletoDTO(
    Long boletoId,
    Long transacaoId,
    String numeroBoleto,
    Float valorBoleto,
    String codigoBarras,
    LocalDate dataDocumento,
    LocalDate dataVencimento,
    String observacao,
    String queryText,
    Float nivelConfianca,
    String nomeBeneficiario,
    String cpfCnpjBeneficiario,
    String enderecoBeneficiario,
    Boolean isPessoaFisica,
    String descricaoSemantica
) {
}
