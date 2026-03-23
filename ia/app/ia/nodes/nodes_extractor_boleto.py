

import logging
from app.core.dependencies import (
    get_boleto_llm,
    get_linha_digitavel_llm,
    get_semantic_boleto_llm,
)
from app.ia.nodes.utils.funcoes_preparo import preparar_mensagem_llm
from app.ia.prompts.prompts_boleto_extractor import (
    EXTRACTION_PROMPT,
    EXTRACTOR_LINHA_DIGITAVEL,
    EXTRACTOR_SEMANTIC,
)
from app.ia.states.state_extractor import GraphState
from app.schemas.boleto_schemas import (
    BoletoCreate,
    DadosSemanticosSchema,
    LinhaDigitavelSchema,
)
from app.utils.boleto_validator import BoletoValidator

logger = logging.getLogger(__name__)

# --- NÓ 3: EXTRATOR (IA) ---
def extrair_dados_boleto_no(state: GraphState) -> GraphState:
    logger.info("--- [3] Extração de Dados de boletos ---")
    erro_anterior = state.get("erro_auditoria", "Nenhum erro encontrado")
    tentativas = state.get("tentativas", 0)

    # Usa o Helper para montar a mensagem
    prompt_sistema = EXTRACTION_PROMPT.format(erro_anterior=erro_anterior)
    messages = preparar_mensagem_llm(prompt_sistema, state)

    try:
        # Chamada ao LLM
        resultado: BoletoCreate = get_boleto_llm().invoke(messages)
        
        return {
            "dados_extraidos": resultado,
            "tentativas": tentativas + 1
        }
    except Exception as e:
        logger.error(f"Erro OpenAI boleto (Extrator): {e}")
        return {
            "erro_auditoria": f"Erro na extração de dados: {str(e)}",
            "tentativas": tentativas + 1,
            "status": "REPROVADO" # Importante setar status para o router saber o que fazer
        }

# --- NÓ 4: AUDITOR DOS DADOS EXTRAIDOS ---
def auditor_dados_extraidos_no(state: GraphState) -> GraphState:
    logger.info("--- [4] Auditoria de Consistência ---")
    
    dados = state.get("dados_extraidos")
    
    # 1. Validação e Extração
    if dados.codigo_barras is not None:
        resultado_validator = BoletoValidator.extrair_dados(dados.codigo_barras)
        
        if not resultado_validator["sucesso"]:
            msg_erro = f"Linha Inválida: {resultado_validator['erro']}"
            logger.warning(msg_erro)
            return {"status": "CORRIGIR_LINHA", "erro_auditoria": msg_erro}

    # 2. Comparação de Valor (OCR vs Código)
    if resultado_validator.get("tipo") == "Bancário":
        valor_codigo = resultado_validator["valor"]
        valor_ocr = dados.valor_boleto or 0.0
        
        if abs(valor_ocr - valor_codigo) > 0.01:
            msg = f"Divergência de Valor: OCR (R${valor_ocr}) != Código (R${valor_codigo})"
            logger.warning(msg)
            # Como o código matemático é mais confiável que o OCR visual, assumimos o do código.
            dados.valor_boleto = valor_codigo 
            return {"dados_extraidos": dados, "status": "APROVADO"}
            
    return {"status": "APROVADO"}

def corrigir_linha_digitavel_no(state: GraphState) -> GraphState:
    logger.info("--- [4.1] Reextrair código de barras ---")
    
    dados = state.get("dados_extraidos")
    messages = preparar_mensagem_llm(EXTRACTOR_LINHA_DIGITAVEL, state)

    try:
        logger.info("Tentando extrair novamente")
        resultado: LinhaDigitavelSchema = get_linha_digitavel_llm().invoke(messages)
        dados.codigo_barras = BoletoValidator.limpar_linha(resultado.linha_digitavel)
        logger.info("Resultado anterior: ", dados.codigo_barras)
        logger.info("Resultado corrigido: ", resultado)
        return {"dados_extraidos": dados, "status": "APROVADO", "erro_auditoria": None}

    except Exception as e:
        logger.error(f"Falha ao corrigir linha: {e}")
        return {"status": "REPROVADO", "erro_auditoria": "Impossível corrigir linha digitável."}

# --- NÓ 5: EXTRATOR DA SEMANTICA DO BOLETO (IA) ---
def extrair_dados_semanticos_no(state: GraphState) -> GraphState:
    logger.info("--- [5] Enriquecimento Semântico (Contexto) ---")
    # Nota: Este nó não incrementa 'tentativas' do fluxo principal de extração
    
    erro_anterior = state.get("erro_auditoria", "Nenhum erro encontrado")
    
    prompt_sistema = EXTRACTOR_SEMANTIC.format(erro_anterior=erro_anterior)
    messages = preparar_mensagem_llm(prompt_sistema, state)

    try:
        resultado: DadosSemanticosSchema = get_semantic_boleto_llm().invoke(messages)
        return {
            "dados_semanticos": resultado
        }
    except Exception as e:
        logger.error(f"Erro OpenAI (Semântico): {e}")
        return {
            "erro_auditoria": f"Erro na extração semântica: {str(e)}"
        }

# --- NÓ 6: JUIZ (VALIDADOR) ---
def juiz_boleto_no(state: GraphState) -> GraphState:
    logger.info("--- [6] Analisando confiança dos dados ---")

    dados: BoletoCreate = state.get("dados_extraidos")
    nivelConfianca: float = 1.0
    erros = []

    if not dados.valor_boleto or dados.valor_boleto <= 0:
        nivelConfianca -= 0.2
        erros.append("O valor do boleto é inválido ou zero")

    if not dados.data_vencimento:
        nivelConfianca -= 0.2
        erros.append("A data de vencimento não foi encontrada")

    if not dados.codigo_barras:
        nivelConfianca -= 0.1

    if erros:
        msg_erros = "; ".join(erros)
        print(f" -> REPROVADO: {msg_erros}")
        return {
            "status": "REPROVADO", 
            "erro_auditoria": msg_erros,
            "nivel_confianca": nivelConfianca
        }

    # state["nivel_confianca"] = nivelConfianca # Não funciona apenas setar no dict de entrada
    print(" -> APROVADO")
    return {
        "status": "APROVADO",
        "erro_auditoria": "",
        "nivel_confianca": nivelConfianca
    }
    