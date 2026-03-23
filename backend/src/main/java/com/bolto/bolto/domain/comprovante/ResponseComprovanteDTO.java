package com.bolto.bolto.domain.comprovante;

import java.time.LocalDate;
import java.util.UUID;

public record ResponseComprovanteDTO(
        UUID id,
        String urlDocumento,
        String nomePagador,
        Float valorPago,
        String codigoBarras,
        LocalDate dataPagamento,
        LocalDate dataVencimento,
        String nomeBeneficiario,
        String cnpjBeneficiario) {
    public static ResponseComprovanteDTO fromEntity(Comprovante comprovante, String urlDocumento) {
        return new ResponseComprovanteDTO(
                comprovante.getId(),
                urlDocumento,
                comprovante.getNomePagador(),
                comprovante.getValorPago(),
                comprovante.getCodigoBarras(),
                comprovante.getDataPagamento(),
                comprovante.getDataVencimento(),
                comprovante.getNomeBeneficiario(),
                comprovante.getCnpjBeneficiario());
    }
}
