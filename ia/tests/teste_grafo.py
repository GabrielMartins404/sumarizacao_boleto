# teste_grafo.py
import os
import sys

# Adiciona o diretório raiz do projeto ao PATH
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
caminho_pdf = os.path.join(BASE_DIR, "comprovante.pdf")

from app.ia.workflows.workflow_extractor import app_graph

# Input inicial
inputs = {
    "caminho_arquivo": caminho_pdf,
    "tentativas": 0
}
print("Iniciando o grafo...")

# O .invoke roda o grafo do início ao fim
resultado = app_graph.invoke(inputs)

print("\n--- Resultado Final do Estado ---")
print(f"Status: {resultado.get('status')}")
print(f"Dados: {resultado.get('dados_extraidos')}")
print(f"Semantico: {resultado.get('dados_semanticos')}")
print(f"Comprovante: {resultado.get('dados_comprovante')}")
print(f"Tentativas: {resultado.get('tentativas')}")