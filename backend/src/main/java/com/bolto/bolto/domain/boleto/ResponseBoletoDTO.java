package com.bolto.bolto.domain.boleto;

import java.time.LocalDate;
import java.util.UUID;

public record ResponseBoletoDTO(
    UUID id,
    String urlDocumento,
    String numeroBoleto,
    Float valorBoleto,
    String codigoBarras,
    LocalDate dataDocumento,
    LocalDate dataVencimento,
    String nomeBeneficiario,
    String cpfCnpjBeneficiario,
    String enderecoBeneficiario,
    Boolean isPessoaFisica
) {
    public static ResponseBoletoDTO fromEntity(Boleto boleto, String urlDocumento) {
        return new ResponseBoletoDTO(
            boleto.getId(),
            urlDocumento,
            boleto.getNumeroBoleto(),
            boleto.getValorBoleto(),
            boleto.getCodigoBarras(),
            boleto.getDataDocumento(),
            boleto.getDataVencimento(),
            boleto.getNomeBeneficiario(),
            boleto.getCpfCnpjBeneficiario(),
            boleto.getEnderecoBeneficiario(),
            boleto.getIsPessoaFisicaBeneficiario()
        );
    }
}
