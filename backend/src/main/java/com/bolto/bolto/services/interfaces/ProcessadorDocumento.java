package com.bolto.bolto.services.interfaces;

import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.documento.TipoDocumento;

//Essa interface é implementada no BoletoServices
public interface ProcessadorDocumento<T> {
    TipoDocumento getTipoSuportado();

    Class<T> getClasseDados();

    void processar(Documento doc, T dadosDaIA, Long transacaoId);
}