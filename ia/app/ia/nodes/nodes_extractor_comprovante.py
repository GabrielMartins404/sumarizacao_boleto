import logging

from app.core.dependencies import get_comprovante_llm
from app.ia.nodes.utils.funcoes_preparo import preparar_mensagem_llm
from app.ia.prompts.prompts_comprovante_extractor import EXTRACTOR_COMPROVANTE
from app.ia.states.state_extractor import GraphState
from app.schemas.comprovante_schema import ComprovanteSchema
from app.utils.boleto_validator import BoletoValidator

logger = logging.getLogger(__name__)
# --- NÓ 3: EXTRATOR (IA) ---
def extrair_dados_comprovante_no(state: GraphState) -> GraphState:
    logger.info("--- [3] Extração dos dados de comprovante (Hard Data) ---")
    erro_anterior = state.get("erro_auditoria", "Nenhum erro encontrado")
    tentativas = state.get("tentativas", 0)

    # Usa o Helper para montar a mensagem
    prompt_sistema = EXTRACTOR_COMPROVANTE.format(erro_anterior=erro_anterior)
    messages = preparar_mensagem_llm(prompt_sistema, state)

    try:
        # Chamada ao LLM
        resultado: ComprovanteSchema = get_comprovante_llm().invoke(messages)
        resultado.codigo_barras = BoletoValidator.limpar_linha(resultado.codigo_barras)
        
        return {
            "dados_comprovante": resultado,
            "tentativas": tentativas + 1
        }
    except Exception as e:
        logger.error(f"Erro OpenAI na extração do comprovante (Extrator): {e}")
        return {
            "erro_auditoria": f"Erro na extração de dados: {str(e)}",
            "tentativas": tentativas + 1,
            "status": "REPROVADO" # Importante setar status para o router saber o que fazer
        }

# --- NÓ 4: JUIZ (VALIDADOR) ---
def juiz_comprovante_no(state: GraphState) -> GraphState:
    logger.info("--- [4] Analisando confiança dos dados ---")

    dados = state.get("dados_comprovante")

    if not dados:
        return {
            "status": "REPROVADO",
            "erro_auditoria": "Nenhum dado foi extraido",
        }

    # Se por algum motivo chegou como dict (serialização), convertemos de volta para objeto
    if isinstance(dados, dict):
        try:
            dados = ComprovanteSchema(**dados)
        except Exception as e:
            return {
                "status": "REPROVADO",
                "erro_auditoria": f"Erro ao converter dados para esquema: {e}",
            }

    nivelConfianca: float = 100
    erros = []

    if not dados.valor_pago or dados.valor_pago <= 0:
        nivelConfianca -= 20
        erros.append("O valor pago é inválido ou zero")
        erros.append("O valor pago é inválido ou zero")

    if not dados.data_pagamento:
        nivelConfianca -= 20
        erros.append("A data de pagamento não foi encontrada")

    if not dados.codigo_barras:
        nivelConfianca -= 10

    if erros:
        msg_erros = "; ".join(erros)
        logger.warning(f" -> REPROVADO: {msg_erros}")
        return {
            "status": "REPROVADO", 
            "erro_auditoria": msg_erros,
            "nivel_confianca": nivelConfianca
        }

    # state["nivel_confianca"] = nivelConfianca # Não funciona apenas setar no dict de entrada
    logger.info(" -> APROVADO")
    return {
        "status": "APROVADO",
        "erro_auditoria": "",
        "nivel_confianca": nivelConfianca
    }
    