package com.bolto.bolto.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bolto.bolto.domain.boleto.Boleto;
import com.bolto.bolto.domain.boleto.ResponseBoletoDTO;
import com.bolto.bolto.domain.boleto.ResponseIABoletoDTO;
import com.bolto.bolto.domain.boleto.StatusPagamento;
import com.bolto.bolto.domain.comprovante.Comprovante;
import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.documento.StatusDocumento;
import com.bolto.bolto.domain.documento.StatusProcessamento;
import com.bolto.bolto.domain.documento.TipoDocumento;
import com.bolto.bolto.domain.subPlanosContas.SubPlanoConta;
import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.repositories.BoletoRepository;
import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.bolto.bolto.services.interfaces.IBeneficiarioServices;
import com.bolto.bolto.services.interfaces.IStorageServices;
import com.bolto.bolto.services.interfaces.ITransacaoCreditoServices;
import com.bolto.bolto.services.interfaces.IUsuarioServices;
import com.bolto.bolto.services.interfaces.ProcessadorDocumento;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoletoServices implements ProcessadorDocumento<ResponseIABoletoDTO> {
    private static final Logger logger = LoggerFactory.getLogger(BoletoServices.class);
    private final BoletoRepository boletoRepository;
    private final SubPlanoContaServices subPlanoContaServices;
    private final IBeneficiarioServices beneficiarioServices;
    private final IUsuarioServices usuarioServices;
    private final IStorageServices storageServices;
    private final ITransacaoCreditoServices transacaoCreditoServices;
    private final ComprovanteServices comprovanteServices;

    @Override
    public TipoDocumento getTipoSuportado() {
        return TipoDocumento.BOLETO;
    }

    @Override
    public Class<ResponseIABoletoDTO> getClasseDados() {
        return ResponseIABoletoDTO.class;
    }

    @Override
    @Transactional
    public void processar(Documento documento, ResponseIABoletoDTO dto, Long transacaoId) {
        logger.info("Processando boleto para documento {}", documento.getId());

        Boleto boleto = new Boleto();
        boleto.atualizarDadosBoleto(dto, documento);

        boleto.setBeneficiario(
                this.beneficiarioServices.cadastrarCasoNaoExista(dto, documento.getUsuario()));

        boolean existeDuplicado = this.boletoRepository
                .existsByCodigoBarrasAndDocumentoUsuarioAndValorBoletoAndNomeBeneficiario(
                        boleto.getCodigoBarras(),
                        documento.getUsuario(),
                        boleto.getValorBoleto(),
                        boleto.getNomeBeneficiario());

        if (existeDuplicado) {
            boleto.setStatusProcessamento(StatusProcessamento.DUPLICADO);
            logger.warn("Boleto duplicado detectado: {}", boleto.getCodigoBarras());
        }

        SubPlanoConta subPlanoConta = this.subPlanoContaServices.buscarSubPlanoMaisSimilar(dto.queryText());
        boleto.setSubPlanoConta(subPlanoConta);
        this.boletoRepository.save(boleto);
        documento.setStatusDocumento(StatusDocumento.CONCLUIDO);
        this.transacaoCreditoServices.concluirTransacao(transacaoId);
    }

    @Transactional(readOnly = true)
    public Boleto buscarBoletoPorId(@NonNull UUID id) {
        Optional<Boleto> boleto = this.boletoRepository.findById(id);
        return boleto
                .orElseThrow(() -> new ResourceNotFoundException("O Boleto com id: " + id + " não foi localizado"));
    }

    @Transactional
    public void vincularComprovanteABoleto(@NonNull UUID id) {
        Comprovante comprovante = this.comprovanteServices.buscarComprovantePorId(id);

        System.out.println("Iniciando vinculação para comprovante: " + id);
        List<Boleto> boletos = this.boletoRepository.findAllByCodigoBarrasAndDocumentoUsuarioAndStatusPagamento(
                comprovante.getCodigoBarras(), comprovante.getDocumento().getUsuario(), StatusPagamento.EM_ABERTO);

        System.out.println("Boletos encontrados para vinculação: " + boletos.size());

        if (boletos.isEmpty()) {
            return;
        }

        boletos.forEach(boleto -> {
            System.out.println("Vinculando comprovante ao boleto: " + boleto.getId());
            boleto.setComprovante(comprovante);
            boleto.setDataPagamento(comprovante.getDataPagamento());
            boleto.setStatusPagamento(StatusPagamento.PAGO);
        });

        this.boletoRepository.saveAll(boletos);
        this.boletoRepository.flush();
    }

    @Transactional(readOnly = true)
    public List<ResponseBoletoDTO> buscarBoletosPorUsuario(Pageable pageable) {
        Usuario usuario = this.usuarioServices.buscarUsuarioLogado();

        Page<Boleto> boletosPage = this.boletoRepository.findByDocumentoUsuario(usuario, pageable);

        return boletosPage
                .map(boleto -> ResponseBoletoDTO.fromEntity(boleto,
                        this.storageServices.getFileUrl(boleto.getDocumento().getUrlArquivo())))
                .getContent();
    }

    @Transactional
    public void deletarBoleto(UUID id) {
        Boleto boleto = buscarBoletoPorId(id);
        this.boletoRepository.delete(boleto);
    }
}
