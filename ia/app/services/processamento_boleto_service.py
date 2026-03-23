import logging
import os
import tempfile
from pathlib import Path
from typing import Dict

from app.core.ports import IFileDownload, IQueueProvider
from app.ia.workflows.workflow_extractor import app_graph
from app.schemas.boleto_schemas import DadosSemanticosSchema
from app.schemas.dados_response_ia import (
    BoletoResponse,
    ComprovanteResponse,
    DadosIniciaisSchema,
)
from app.schemas.documento_schema import DocumentoResponseSchema, TipoDocumento

UPLOAD_DIR = "uploads"
os.makedirs(UPLOAD_DIR, exist_ok=True)
logger = logging.getLogger(__name__)

class ProcessamentoDocumentoService:
    def __init__(self, queue_provider: IQueueProvider, downloader: IFileDownload) -> None:
        self.queue = queue_provider
        self.download = downloader

    def processar_mensagem_fila(self, msg: Dict):
        documento_id = msg.get("documentoId")
        logger.info(f"Iniciando processamento Documento ID: {documento_id}")

        try: 
            dados_iniciais = DadosIniciaisSchema(
                transacao_id=msg.get('transacaoId'),
                documento_id=documento_id,
                url_minio=msg.get('urlMinio'),
                nome_arquivo=msg.get('nomeArquivo', 'padrao.pdf'),
                file_content=None
            )
            content = self.download.baixar_arquivo(dados_iniciais.url_minio)
            dados_iniciais.file_content = content

            resultado = self._executar_analise_ia(dados_iniciais)

            self._enviar_callback(resultado)

        except Exception as e:
            logger.exception(f"Erro crítico ao processar documento {documento_id}")
            # Envia para fila de erro técnico
            self.queue.enviar_erro({
                "transacaoId": msg.get('transacaoId'),
                "boletoId": documento_id,
                "erro": str(e)
            })

    def _executar_analise_ia(self, dados: DadosIniciaisSchema) -> Dict:
        """Executa o LangGraph e trata o arquivo temporário (Compatível com Windows)"""
        extensao = Path(dados.nome_arquivo).suffix or ".pdf"
        
        temp_file = tempfile.NamedTemporaryFile(suffix=extensao, delete=False)
        caminho_arquivo = Path(temp_file.name)

        try:
            
            temp_file.write(dados.file_content)
            temp_file.close() 

            logger.info("Invocando LangGraph...")
            resultado_grafo = app_graph.invoke({
                "caminho_arquivo": str(caminho_arquivo),
                "tentativas": 0
            })
            
            return self._interpretar_resultado_grafo(resultado_grafo, dados)

        finally:
            # 4. Limpeza manual garantida, independente de dar erro ou sucesso
            if caminho_arquivo.exists():
                caminho_arquivo.unlink()


    def _interpretar_resultado_grafo(self, resultado_grafo: Dict, dados_originais: DadosIniciaisSchema) -> Dict:
        status_final = resultado_grafo.get("status")
        tipo_documento = resultado_grafo.get("tipo_documento")
        nivel_confianca = resultado_grafo.get("nivel_confianca", 0.0)

        if status_final != "APROVADO":
            return {
                "status": "REPROVADO",
                "payload": {
                    "boletoId": dados_originais.documento_id,
                    "transacaoId": dados_originais.transacao_id,
                    "motivo": resultado_grafo.get('erro_auditoria', 'Reprovado pela IA')
                }
            }

        dados_retorno = None

        try:
            if tipo_documento == TipoDocumento.BOLETO:
                dados_retorno = self._montar_boleto(resultado_grafo, dados_originais, nivel_confianca)
            elif tipo_documento == TipoDocumento.COMPROVANTE:
                dados_retorno = self._montar_comprovante(resultado_grafo, dados_originais, nivel_confianca)
            
            if dados_retorno:
                return {"status": "APROVADO", "payload": dados_retorno.model_dump(mode='json')}
        except Exception as e:
            logger.error(f"Erro de parsing dos dados: {e}")

        return {
                "status": "REPROVADO", 
                "payload": {
                    "boletoId": dados_originais.documento_id, 
                    "erro": "Erro de Parsing"
                }
            }

    def _montar_boleto(self, resultado, dados_originais: DadosIniciaisSchema, confianca):
        dados_boletos = resultado.get("dados_extraidos", {})
        raw_semanticos = resultado.get("dados_semanticos") or {}
        try:
            dados_semanticos = raw_semanticos
        except Exception:
            dados_semanticos = DadosSemanticosSchema(
                atividade_beneficiario="Não identificado",
                resumo_para_vetor="Sem resumo disponível",
                categoria_macro="Outros"
            )

        return DocumentoResponseSchema(
            documentoId=str(dados_originais.documento_id),
            transacaoId=dados_originais.transacao_id,
            tipoDocumento=TipoDocumento.BOLETO,
            nivelConfianca=confianca,
            dados=BoletoResponse.gerar_boleto_response(dados_boletos, dados_semanticos).model_dump(mode='json')
        )
    
    def _montar_comprovante(self, resultado, dados_originais: DadosIniciaisSchema, confianca):
        dados_comprovante = resultado.get("dados_comprovante", {})
        print(dados_comprovante)
        print("Tipo: ", type(dados_comprovante))
        return DocumentoResponseSchema(
            documentoId=str(dados_originais.documento_id),
            transacaoId=dados_originais.transacao_id,
            tipoDocumento=TipoDocumento.COMPROVANTE,
            nivelConfianca=confianca,
            dados=ComprovanteResponse.gerar_comprovante_response(dados_comprovante).model_dump(mode='json')
        )
    

    def _enviar_callback(self, resultado: Dict):
        payload = resultado["payload"]
        
        if resultado["status"] == "APROVADO":
            logger.info(f"Sucesso. Enviando callback para Doc ID: {payload.get('documentoId')}")
            self.queue.enviar_sucesso(payload)
        else:
            logger.warning(f"Reprovado/Erro. Enviando para fila de erro: {payload}")
            self.queue.enviar_erro(payload)