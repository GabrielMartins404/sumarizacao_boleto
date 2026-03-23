package com.bolto.bolto.domain.beneficiario;

import com.bolto.bolto.domain.boleto.ResponseIABoletoDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RequestBeneficiarioDTO(
    @NotBlank(message = "O nome do beneficiário não pode ser nem vazio ou nulo")
    String nome,

    //Adicionar validador de CNPJ
    @NotBlank(message = "O CPF/CNPJ do beneficiário não pode ser nem vazio ou nulo")
    String cpfCnpj,

    String endereco,
    
    Boolean isPessoaFisica,
    
    @Email(message = "O email do beneficiário não é válido")
    String email,
    
    String telefone
) {
    public static RequestBeneficiarioDTO fromResponseBoletoIADTO(ResponseIABoletoDTO dto){
        return new RequestBeneficiarioDTO(
            dto.nomeBeneficiario(),
            dto.cpfCnpjBeneficiario(),
            dto.enderecoBeneficiario(),
            dto.isPessoaFisica(),
            null,
            null
        );
    }
}
