import base64
from typing import List

from langchain_core.messages import BaseMessage, HumanMessage, SystemMessage
from pypdf import PdfReader

from app.ia.states.state_extractor import GraphState


def encode_image(image_path):
    with open(image_path, "rb") as image_file:
        return base64.b64encode(image_file.read()).decode('utf-8')

def preparar_mensagem_llm(prompt_sistema: str, state: GraphState) -> List[BaseMessage]:
    """
    Função auxiliar que monta a lista de mensagens para o LLM,
    lidando automaticamente com a decisão entre Texto vs. Imagem.
    """
    texto_entrada = state.get("text_content")
    image_base64 = state.get("image_base64")
    
    messages = [SystemMessage(content=prompt_sistema)]

    if image_base64:
        # Se tem imagem, mandamos a imagem. 
        # O custo é maior, mas a precisão para boletos escaneados exige isso.
        messages.append(
            HumanMessage(
                content=[
                    {"type": "text", "text": "Analise o documento fornecido nesta imagem:"},
                    {
                        "type": "image_url",
                        "image_url": {"url": f"data:image/jpeg;base64,{image_base64}"},
                    },
                ]
            )
        )
    elif texto_entrada:
        # Se tem texto extraído do PDF, mandamos texto (Mais barato e rápido)
        messages.append(HumanMessage(content=f"Conteúdo do documento:\n{texto_entrada}"))
    else:
        raise ValueError("O estado não possui nem texto nem imagem para processar.")
        
    return messages


def filtrar_paginas_relevantes(pdf_reader: PdfReader) -> str:
    total_paginas = len(pdf_reader.pages)

    # Caso simples
    if total_paginas == 1:
        return pdf_reader.pages[0].extract_text() or ""

    texto_final = ""

    termos_chave = [
        "valor a pagar",
        "vencimento",
        "linha digitável",
        "código de barras",
        "autenticação mecânica",
        "pagar via pix",
        "total a pagar",
        "pix copia e cola",
        "nosso número"
    ]

    for i, page in enumerate(pdf_reader.pages):
        conteudo = page.extract_text()
        if not conteudo:
            continue

        conteudo_lower = conteudo.lower()

        if any(termo in conteudo_lower for termo in termos_chave):
            texto_final += f"\n--- PÁGINA {i + 1} ---\n{conteudo}\n"

    # Fallback de segurança
    if not texto_final.strip():
        print("-> Aviso: Nenhuma página relevante identificada. Usando documento completo.")
        for i, page in enumerate(pdf_reader.pages):
            texto = page.extract_text()
            if texto:
                texto_final += f"\n--- PÁGINA {i + 1} ---\n{texto}\n"

    return texto_final.strip()