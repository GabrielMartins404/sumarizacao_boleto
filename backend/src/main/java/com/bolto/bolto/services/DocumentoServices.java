package com.bolto.bolto.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.documento.DocumentoMensagemDTO;
import com.bolto.bolto.domain.documento.RequestRenomearDocumentoDTO;
import com.bolto.bolto.domain.documento.RequestUploadDocumento;
import com.bolto.bolto.domain.documento.ResponseIADadosDTO;
import com.bolto.bolto.domain.documento.TabelaPrecosDocumento;
import com.bolto.bolto.domain.documento.TipoDocumento;
import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.repositories.DocumentoRepository;
import com.bolto.bolto.services.exceptions.BusinessRuleException;
import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.bolto.bolto.services.exceptions.UploadException;
import com.bolto.bolto.services.interfaces.ICarteiraServices;
import com.bolto.bolto.services.interfaces.IStorageServices;
import com.bolto.bolto.services.interfaces.IUsuarioServices;
import com.bolto.bolto.services.interfaces.ProcessadorDocumento;
import com.bolto.bolto.services.utils.FileRenameUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.NonNull;

@Service
public class DocumentoServices {

    private static final Logger logger = LoggerFactory.getLogger(DocumentoServices.class);
    private final DocumentoRepository documentoRepository;
    private final IUsuarioServices usuarioServices;
    private final IStorageServices storageServices;
    private final ICarteiraServices carteiraServices;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    private final Map<TipoDocumento, ProcessadorDocumento<?>> estrategias;

    private static final List<String> TIPOS_ARQUIVOS_PERMITIDOS = List.of("image/jpeg", "image/png", "application/pdf");
    private static final String FILA_PROCESSAMENTO = "documentos:fila_processamento";

    public DocumentoServices(
            DocumentoRepository documentoRepository,
            IUsuarioServices usuarioServices,
            IStorageServices storageServices,
            ICarteiraServices carteiraServices,
            RedisTemplate<String, String> redisTemplate,
            ObjectMapper objectMapper,
            List<ProcessadorDocumento<?>> listaProcessadores) {

        this.documentoRepository = documentoRepository;
        this.usuarioServices = usuarioServices;
        this.storageServices = storageServices;
        this.carteiraServices = carteiraServices;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;

        // Transforma List<Processador> em Map<Tipo, Processador>
        this.estrategias = listaProcessadores.stream()
                .collect(Collectors.toMap(ProcessadorDocumento::getTipoSuportado, p -> p));

        System.out.println("Estratégias carregadas: " + this.estrategias.keySet());
    }

    @Transactional(readOnly = true)
    public Documento buscarDocumentoPorId(@NonNull UUID id) {
        return this.documentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("O Documento com id: " + id + " não foi localizado"));
    }

    @Transactional(readOnly = true)
    public List<Documento> buscarDocumentosPorIds(@NonNull List<UUID> ids) {
        return this.documentoRepository.findAllById(ids);
    }

    @Transactional
    public void aplicarNomesPersonalizados(RequestRenomearDocumentoDTO dto) {
        List<Documento> documentos = this.documentoRepository.findAllById(dto.ids());
        for (Documento documento : documentos) {
            String novoNome = FileRenameUtils.gerarNomeArquivo(dto.template(), documento);
            documento.setNomeModificado(novoNome);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void uploadDocumento(RequestUploadDocumento dto) {
        Usuario usuario = this.usuarioServices.buscarUsuarioLogado();

        int custoEstimado = dto.documento().stream()
                .mapToInt(file -> TabelaPrecosDocumento.calcularCustoPorTipo(file.getContentType()))
                .sum();

        if (usuario.getCarteira().getSaldoAtual() < custoEstimado) {
            throw new BusinessRuleException("Saldo insuficiente para processar os documentos.");
        }

        List<Documento> documentosSalvos = new ArrayList<>();

        for (MultipartFile arquivo : dto.documento()) {
            try {
                String url = this.storageServices.uploadFile(arquivo, TIPOS_ARQUIVOS_PERMITIDOS);

                String tipoArquivo = arquivo.getContentType();
                System.out.println("Custo: " + TabelaPrecosDocumento.calcularCustoPorTipo(tipoArquivo));

                Documento documento = new Documento();
                documento.configurarSalvamentoInicial(arquivo.getOriginalFilename(), url, usuario,
                        TabelaPrecosDocumento.calcularCustoPorTipo(tipoArquivo));
                documentosSalvos.add(this.documentoRepository.save(documento));

            } catch (Exception e) {
                throw new UploadException("Erro ao salvar arquivo " + arquivo.getOriginalFilename());
            }
        }

        Map<UUID, Long> transacoesIds = this.carteiraServices.realizarConsumoEmLote(
                usuario.getCarteira().getId(),
                documentosSalvos);

        for (Documento doc : documentosSalvos) {
            Long idTransacao = transacoesIds.get(doc.getId());

            if (idTransacao == null) {
                throw new BusinessRuleException(
                        "Erro crítico: Transação não encontrada para o documento " + doc.getId());
            }

            enviarParaProcessamentoAssincrono(doc, idTransacao);
        }
    }

    private void enviarParaProcessamentoAssincrono(Documento documento, Long idTransacao) {
        try {
            String urlPublica = this.storageServices.getFileUrl(documento.getUrlArquivo());

            DocumentoMensagemDTO mensagem = new DocumentoMensagemDTO(
                    documento.getId(),
                    idTransacao,
                    urlPublica,
                    documento.getNomeArquivo());

            String jsonMensagem = objectMapper.writeValueAsString(mensagem);
            redisTemplate.opsForList().leftPush(FILA_PROCESSAMENTO, jsonMensagem);

        } catch (Exception e) {
            throw new BusinessRuleException("Erro ao enfileirar documento para IA.");
        }
    }

    @SuppressWarnings("unchecked")
    @Transactional
    public void classificarEProcessar(ResponseIADadosDTO dto) {
        logger.info("Iniciando processamento IA para documento {}", dto.documentoId());

        Documento documento = this.buscarDocumentoPorId(dto.documentoId());

        ProcessadorDocumento estrategia = this.estrategias.get(dto.tipoDocumento());
        if (estrategia == null) {
            throw new BusinessRuleException("Tipo de documento não suportado: " + dto.tipoDocumento());
        }

        // Atualiza entidade
        documento.setNivelConfiancaSumarizacao(dto.nivelConfianca());
        documento.setTipoDocumento(dto.tipoDocumento());

        // Converte dados e processa
        JsonNode dadosNode = dto.dados();
        Object dadosTipados = objectMapper.convertValue(dadosNode, estrategia.getClasseDados());

        estrategia.processar(documento, dadosTipados, dto.transacaoId());
    }
}