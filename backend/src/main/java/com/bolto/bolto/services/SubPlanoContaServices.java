package com.bolto.bolto.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bolto.bolto.domain.planosContas.PlanoConta;
import com.bolto.bolto.domain.subPlanosContas.RequestSubPlanoContaDTO;
import com.bolto.bolto.domain.subPlanosContas.ResponseSubPlanoContaDTO;
import com.bolto.bolto.domain.subPlanosContas.ResultadoSimilaridadeProjection;
import com.bolto.bolto.domain.subPlanosContas.SubPlanoConta;
import com.bolto.bolto.repositories.SubPlanoContaRepository;
import com.bolto.bolto.services.exceptions.ResourceNotFoundException;
import com.bolto.bolto.services.interfaces.IPlanoContaServices;
import com.bolto.bolto.services.interfaces.ISubPlanoContaServices;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SubPlanoContaServices implements ISubPlanoContaServices {
    private final SubPlanoContaRepository subPlanoContaRepository;
    private final EmbeddingModel embeddingModel;
    private final IPlanoContaServices planoContaServices;
    private final ChatClient chatClient;

    @Transactional(readOnly = true)
    public SubPlanoConta buscarSubPlanoContaPorId(@NonNull Long id) {
        Optional<SubPlanoConta> subPlanoConta = this.subPlanoContaRepository.findById(id);
        return subPlanoConta
                .orElseThrow(
                        () -> new ResourceNotFoundException("O Sub Plano Conta com id: " + id + " não foi localizado"));
    }

    @Transactional(readOnly = true)
    public List<ResponseSubPlanoContaDTO> buscarSubPlanosContas(Pageable pageable) {
        List<SubPlanoConta> subPlanosContas = this.subPlanoContaRepository.findAll(pageable).getContent();
        return subPlanosContas.stream().map(ResponseSubPlanoContaDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public SubPlanoConta buscarSubPlanoMaisSimilar(String descricaoBoleto) {

        if (descricaoBoleto == null || descricaoBoleto.trim().isEmpty()) {
            System.out.println("Descrição do boleto vazia ou nula " + descricaoBoleto);
            return null;
        }

        float[] vetorPergunta = gerarVetor(descricaoBoleto);

        List<ResultadoSimilaridadeProjection> candidatos = this.subPlanoContaRepository
                .buscarPorSimilaridade(vetorPergunta);

        // Se não veio nada do banco, nem gasta token com a LLM
        if (candidatos.isEmpty()) {
            return null;
        }

        String listaOpcoes = candidatos.stream()
                .map(c -> String.format(
                        "- ID: %d | Nome: %s | Contexto: %s",
                        c.getId(),
                        c.getDescricao(),
                        c.getDescricaoSemantica()))
                .collect(Collectors.joining("\n"));

        String template = """
                Atue como um contador sênior. Classifique esta despesa:
                DESPESA: {despesa}

                Opções do Plano de Contas:
                {opcoes}

                Regra: Retorne APENAS os dígitos do ID da opção que mais se assemelhe com a descrição da DESPESA.
                NÃO INVENTE OU ADICIONE NENHUM ID QUE NÃO ESTEJA NA LISTA DE OPÇÕES.
                Se nenhuma opção for minimamente adequada, retorne 0.
                """;

        PromptTemplate promptTemplate = new PromptTemplate(template);
        promptTemplate.add("despesa", descricaoBoleto);
        promptTemplate.add("opcoes", listaOpcoes);

        OpenAiChatOptions options = new OpenAiChatOptions();
        options.setTemperature(0.6f);

        Prompt prompt = new Prompt(
                promptTemplate.create().getInstructions(),
                options);

        String respostaRaw = chatClient
                .prompt(prompt)
                .call()
                .content();

        // Sanitização para evitar erro de parse
        String idLimpo = respostaRaw.replaceAll("[^0-9]", "");

        if (idLimpo.isEmpty())
            return null;

        Long idEscolhido = Long.parseLong(idLimpo);
        System.out.println("ID escolhido: " + idEscolhido);

        if (idEscolhido == 0)
            return null;

        return this.buscarSubPlanoContaPorId(idEscolhido);
    }

    @Transactional
    public ResponseSubPlanoContaDTO cadastrarSubPlanoConta(RequestSubPlanoContaDTO dto) {
        PlanoConta planoConta = this.planoContaServices.buscarPlanoContaPorId(dto.planoContaId());

        SubPlanoConta subPlanoConta = new SubPlanoConta();
        // Gerar o vetor de embedding
        float[] vetor = gerarVetor(dto.descricaoSemantica());
        subPlanoConta.setEmbedding(vetor);
        subPlanoConta.configurarCadastroSubPlanoConta(dto, planoConta);
        this.subPlanoContaRepository.save(subPlanoConta);

        return ResponseSubPlanoContaDTO.fromEntity(subPlanoConta);
    }

    @Transactional
    public ResponseSubPlanoContaDTO atualizarSubPlanoConta(Long id, RequestSubPlanoContaDTO dto) {
        SubPlanoConta subPlanoConta = this.buscarSubPlanoContaPorId(id);
        PlanoConta planoConta = this.planoContaServices.buscarPlanoContaPorId(dto.planoContaId());

        subPlanoConta.configurarCadastroSubPlanoConta(dto, planoConta);
        return ResponseSubPlanoContaDTO.fromEntity(this.subPlanoContaRepository.save(subPlanoConta));
    }

    @Transactional
    public void deletarSubPlanoConta(Long id) {
        SubPlanoConta subPlanoConta = this.buscarSubPlanoContaPorId(id);
        this.subPlanoContaRepository.delete(subPlanoConta);
    }

    private float[] gerarVetor(String texto) {
        List<Double> response = embeddingModel.embed(texto);
        // Conversão chata de List<Double> para float[] primitiva
        float[] floatArray = new float[response.size()];
        for (int i = 0; i < response.size(); i++) {
            floatArray[i] = response.get(i).floatValue();
        }
        return floatArray;
    }
}
