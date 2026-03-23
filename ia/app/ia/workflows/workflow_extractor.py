from langgraph.graph import END, StateGraph

from app.ia.nodes.nodes_extractor_boleto import (
    auditor_dados_extraidos_no,
    extrair_dados_boleto_no,
    corrigir_linha_digitavel_no, # Nome atualizado da refatoração anterior
    extrair_dados_semanticos_no,
    juiz_boleto_no,
)
from app.ia.nodes.nodes_extractor_comprovante import (
    extrair_dados_comprovante_no,
    juiz_comprovante_no,
)
from app.ia.nodes.nodes_initial import determinar_tipo_documento_no, ler_arquivo_no
from app.ia.states.state_extractor import GraphState
from app.schemas.documento_schema import TipoDocumento


def router_tipo_documento(state: GraphState):
    """Encaminha para o fluxo correto ou encerra se for lixo."""
    tipo = state.get("tipo_documento")
    if tipo == TipoDocumento.BOLETO:
        return "boleto"
    elif tipo == TipoDocumento.COMPROVANTE:
        return "comprovante"
    return "encerrar"

def router_auditor_boleto(state: GraphState):
    """O Auditor validou a matemática. E agora?"""
    status = state.get("status")
    if status == "APROVADO":
        return "seguir_para_semantica"
    elif status == "CORRIGIR_LINHA":
        return "tentar_corrigir_linha"
    return "reprovado_encerrar"

def router_juiz(state: GraphState):
    """Decisão final com limite de tentativas."""
    status = state.get("status")
    tentativas = state.get("tentativas", 0) # CORREÇÃO: Pegando do estado com fallback

    if status == "APROVADO":
        return "sucesso_fim"
    
    # Só tenta de novo se for boleto e não estourou as tentativas
    if status == "REPROVADO" and tentativas < 3 and state.get("tipo_documento") == TipoDocumento.BOLETO:
        return "tentar_novamente"

    return "reprovado_fim"

workflow = StateGraph(GraphState)

# 1. Adicionando Nós
workflow.add_node("leitura_dados", ler_arquivo_no)
workflow.add_node("determinar_tipo_documento", determinar_tipo_documento_no)

workflow.add_node("extrair_dados_boleto", extrair_dados_boleto_no)
workflow.add_node("auditor_dados", auditor_dados_extraidos_no)
workflow.add_node("corrigir_linha", corrigir_linha_digitavel_no) 
workflow.add_node("extrair_semantica", extrair_dados_semanticos_no)
workflow.add_node("juiz_boleto", juiz_boleto_no)

workflow.add_node("extrair_dados_comprovante", extrair_dados_comprovante_no)
workflow.add_node("juiz_comprovante", juiz_comprovante_no)

# 2. Conectando as Arestas (A lógica do fluxo)

workflow.set_entry_point("leitura_dados")
workflow.add_edge("leitura_dados", "determinar_tipo_documento")

# ROUTER 1: Divisão Boleto x Comprovante
workflow.add_conditional_edges(
    "determinar_tipo_documento",
    router_tipo_documento,
    {
        "boleto": "extrair_dados_boleto",
        "comprovante": "extrair_dados_comprovante",
        "encerrar": END
    }
)

# FLUXO DE BOLETO
workflow.add_edge("extrair_dados_boleto", "auditor_dados")

# ROUTER 2: O Auditor avalia a matemática (Bifurcação)
workflow.add_conditional_edges(
    "auditor_dados",
    router_auditor_boleto,
    {
        "seguir_para_semantica": "extrair_semantica", # Se matemática OK, avança
        "tentar_corrigir_linha": "corrigir_linha",    # Se matemática errada, corrige
        "reprovado_encerrar": END
    }
)

# ROUTER 3: Após a correção da linha
workflow.add_edge("auditor_dados", "extrair_semantica")
workflow.add_edge("extrair_semantica", "juiz_boleto")

# ROUTER 4: O Juiz (Aprova ou Tenta de novo)
workflow.add_conditional_edges(
    "juiz_boleto",
    router_juiz,
    {
        "sucesso_fim": END,
        "reprovado_fim": END
    }
)

# FLUXO DE COMPROVANTE
workflow.add_edge("extrair_dados_comprovante", "juiz_comprovante")
workflow.add_conditional_edges(
    "juiz_comprovante",
    router_juiz,
    {
        "sucesso_fim": END,
        "reprovado_fim": END
    }
)

# 3. Compilando o Grafo
app_graph = workflow.compile()