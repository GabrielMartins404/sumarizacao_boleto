package com.bolto.bolto.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bolto.bolto.domain.comprovante.Comprovante;
import com.bolto.bolto.domain.comprovante.ResponseComprovanteDTO;
import com.bolto.bolto.domain.comprovante.ResponseIAComprovanteDTO;
import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.documento.StatusDocumento;
import com.bolto.bolto.domain.documento.StatusProcessamento;
import com.bolto.bolto.domain.documento.TipoDocumento;
import com.bolto.bolto.domain.transacaoCredito.StatusTransacao;
import com.bolto.bolto.domain.transacaoCredito.TransacaoCredito;
import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.repositories.ComprovanteRepository;
import com.bolto.bolto.services.events.boletos.records.VicularBoletoAComprovanteEvent;
import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.bolto.bolto.services.interfaces.IStorageServices;
import com.bolto.bolto.services.interfaces.IUsuarioServices;
import com.bolto.bolto.services.interfaces.ProcessadorDocumento;
import com.bolto.bolto.services.interfaces.ITransacaoCreditoServices;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComprovanteServices implements ProcessadorDocumento<ResponseIAComprovanteDTO> {
    private final ComprovanteRepository comprovanteRepository;
    private final IUsuarioServices usuarioServices;
    private final IStorageServices storageServices;
    private final ApplicationEventPublisher eventPublisher;
    private final ITransacaoCreditoServices transacaoCreditoServices;

    @Override
    public TipoDocumento getTipoSuportado() {
        return TipoDocumento.COMPROVANTE;
    }

    @Override
    public Class<ResponseIAComprovanteDTO> getClasseDados() {
        return ResponseIAComprovanteDTO.class;
    }

    @Override
    @Transactional
    public void processar(Documento documento, ResponseIAComprovanteDTO dto, Long transacaoId) {
        System.out.println("Gerando comprovante com id " + documento.getId());
        Comprovante comprovante = new Comprovante();
        comprovante.atualizarDadosComprovante(dto, documento);

        TransacaoCredito transacaoCredito = this.transacaoCreditoServices
                .buscarTransacaoCreditoPorId(transacaoId);

        if (this.comprovanteRepository
                .existsByCodigoBarrasAndDocumentoUsuarioAndValorPagoAndDataPagamentoAndDataVencimento(
                        comprovante.getCodigoBarras(), documento.getUsuario(), comprovante.getValorPago(),
                        comprovante.getDataPagamento(), comprovante.getDataVencimento())) {
            comprovante.setStatusProcessamento(StatusProcessamento.DUPLICADO);
        }
        transacaoCredito.setStatusTransacao(StatusTransacao.CONCLUIDO);
        documento.setStatusDocumento(StatusDocumento.CONCLUIDO);
        this.comprovanteRepository.save(comprovante);
        this.eventPublisher.publishEvent(new VicularBoletoAComprovanteEvent(comprovante.getId()));
    }

    @Transactional(readOnly = true)
    public Comprovante buscarComprovantePorId(@NonNull UUID id) {
        Optional<Comprovante> comprovante = this.comprovanteRepository.findById(id);
        return comprovante
                .orElseThrow(
                        () -> new ResourceNotFoundException("O Comprovante com id: " + id + " não foi localizado"));
    
    }

    @Transactional(readOnly = true)
    public List<ResponseComprovanteDTO> buscarComprovantesPorUsuario(Pageable pageable) {
        Usuario usuario = this.usuarioServices.buscarUsuarioLogado();

        Page<Comprovante> comprovantesPage = this.comprovanteRepository.findByDocumentoUsuario(usuario, pageable);

        return comprovantesPage
                .map(comprovante -> ResponseComprovanteDTO.fromEntity(comprovante,
                        this.storageServices.getFileUrl(comprovante.getDocumento().getUrlArquivo())))
                .getContent();
    }

    @Transactional
    public void deletarComprovante(UUID id) {
        Comprovante comprovante = buscarComprovantePorId(id);
        this.comprovanteRepository.delete(comprovante);
    }
}
