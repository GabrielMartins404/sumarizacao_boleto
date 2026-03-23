package com.bolto.bolto.services.interfaces;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.bolto.bolto.domain.beneficiario.Beneficiario;
import com.bolto.bolto.domain.beneficiario.RequestBeneficiarioDTO;
import com.bolto.bolto.domain.beneficiario.ResponseBeneficiarioDTO;
import com.bolto.bolto.domain.boleto.ResponseIABoletoDTO;
import com.bolto.bolto.domain.usuario.Usuario;

import lombok.NonNull;

public interface IBeneficiarioServices {
    Beneficiario buscarBeneficiarioPorId(@NonNull Long id);

    List<ResponseBeneficiarioDTO> buscarBeneficiariosPorUsuario(Pageable pageable);

    Beneficiario cadastrarCasoNaoExista(ResponseIABoletoDTO dto, Usuario usuario);

    void cadastrarBeneficiario(RequestBeneficiarioDTO dto);

    void atualizarBeneficiario(Long id, RequestBeneficiarioDTO dto);

    void deletarBeneficiario(Long id);
}
