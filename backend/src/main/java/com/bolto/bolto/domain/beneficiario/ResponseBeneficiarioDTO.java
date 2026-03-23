package com.bolto.bolto.domain.beneficiario;

public record ResponseBeneficiarioDTO(
    Long id,
    String nome,
    String email,
    String cpf,
    String telefone,
    String endereco
) {
    public static ResponseBeneficiarioDTO fromEntity(Beneficiario beneficiario) {
        return new ResponseBeneficiarioDTO(
            beneficiario.getId(),
            beneficiario.getNome(),
            beneficiario.getEmail(),
            beneficiario.getCpfCnpj(),
            beneficiario.getTelefone(),
            beneficiario.getEndereco()
        );
    }
}
