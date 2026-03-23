import logging
from pathlib import Path
from typing import Any, Dict

from app.core.dependencies import get_classificar_llm
from app.ia.nodes.utils.funcoes_preparo import (
    encode_image,
    filtrar_paginas_relevantes,
    preparar_mensagem_llm,
)
from app.ia.prompts.prompt_initial_extractor import EXTRACTION_TYPE_DOCUMENT
from app.ia.states.state_extractor import GraphState
from app.schemas.documento_schema import DocumentoSchema

LIMITE_CARACTERES_PDF_TEXTO = 50 
FORMATOS_IMAGEM_SUPORTADOS = {".png", ".jpg", ".jpeg"}
logger = logging.getLogger(__name__)

# --- NÓ 1 (EXTRAÇÃO DOS DADOS) ---
def ler_arquivo_no(state: GraphState) -> Dict[str, Any]:
    arquivo_caminho = Path(state.get("caminho_arquivo", ""))
    logger.info(f"--- [1] Lendo arquivo: {arquivo_caminho.name} ---")

    if not arquivo_caminho.exists():
        return {"status": "REPROVADO", "erro_auditoria": "Arquivo não encontrado."}

    extensao = arquivo_caminho.suffix.lower()

    try:
        if extensao == ".pdf":
            return _processar_pdf(arquivo_caminho)

        elif extensao in FORMATOS_IMAGEM_SUPORTADOS:
            logger.info(" -> Arquivo é imagem. Convertendo para Base64.")
            return {"image_base64": encode_image(str(arquivo_caminho)), "text_content": None}

        else:
            return {"status": "REPROVADO", "erro_auditoria": f"Formato {extensao} não suportado."}

    except Exception as e:
        logger.exception("Erro grave no carregador de arquivos")
        return {"status": "REPROVADO", "erro_auditoria": f"Erro interno: {str(e)}"}


def _processar_pdf(arquivo_caminho: Path) -> Dict[str, Any]:
    """Sub-função para respeitar o Princípio de Responsabilidade Única (SRP)"""
    from pypdf import PdfReader 
    reader = PdfReader(arquivo_caminho)
    texto_filtrado = filtrar_paginas_relevantes(reader)
    
    # Se o PDF tiver muito pouco texto, assumimos que é uma imagem escaneada
    if len(texto_filtrado.strip()) < LIMITE_CARACTERES_PDF_TEXTO:
        logger.info(" -> PDF com pouco texto (possível scan). Convertendo para imagem.")
        return {"image_base64": encode_image(str(arquivo_caminho)), "text_content": None}

    logger.info(" -> PDF de texto nativo lido com sucesso.")
    return {"text_content": texto_filtrado, "image_base64": None}

# --- NÓ 2: EXTRATOR (IA) ---
def determinar_tipo_documento_no(state: GraphState) -> Dict[str, Any]:
    logger.info("--- [2] Determinando tipo de documento ---")

    # Usa o Helper para montar a mensagem
    messages = preparar_mensagem_llm(EXTRACTION_TYPE_DOCUMENT, state)
    llm_estruturado = get_classificar_llm()
    try:
        # Chamada ao LLM
        resultado: DocumentoSchema = llm_estruturado.invoke(messages)
        logger.info(f"Tipo determinado: {resultado.tipo_documento.value}")
        return {
            "tipo_documento": resultado.tipo_documento
        }
    except Exception as e:
        logger.error(f"Erro OpenAI (Classificador): {e}")
        return {
            "erro_auditoria": f"Erro na extração de dados: {str(e)}",
            "status": "REPROVADO" # Importante setar status para o router saber o que fazer
        }