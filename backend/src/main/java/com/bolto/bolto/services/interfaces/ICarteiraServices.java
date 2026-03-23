package com.bolto.bolto.services.interfaces;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.bolto.bolto.domain.carteira.RequestAtualizaCarteiraDTO;
import com.bolto.bolto.domain.documento.Documento;

public interface ICarteiraServices {

    void realizarConsumo(Long id, Integer quantidadeTotal, Documento documento, String referencia);

    Map<UUID, Long> realizarConsumoEmLote(Long carteiraId, List<Documento> documentos);

    void realizarEstorno(Long transacaoId, String motivo);

    void adicionarCompra(RequestAtualizaCarteiraDTO dto);

    void adicionarBonus(RequestAtualizaCarteiraDTO dto);

}
