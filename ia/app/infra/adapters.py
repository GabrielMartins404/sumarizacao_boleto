import json
import logging

import redis
import requests

from app.core.config import settings
from app.core.ports import IFileDownload, IQueueProvider
from app.schemas.documento_schema import DocumentoResponseSchema, ErroResponseSchema

logger = logging.getLogger(__name__)

class RedisQueueAdapter(IQueueProvider):
    def __init__(self) -> None:
        self.client = redis.Redis(
            host=settings.REDIS_HOST,
            port=settings.REDIS_PORT,
            db=settings.REDIS_DB
        )
    
    def enviar_sucesso(self, dados: DocumentoResponseSchema) -> None:
        try:
            logger.info("Enviando dados para fila do redis")
            self.client.lpush(settings.FILA_SUCESSO, json.dumps(dados))
        except Exception as e:
            logger.error(f"Erro ao inserir dado de sucesso na fila {e}")

    def enviar_erro(self, dados: ErroResponseSchema) -> None:
        try:
            logger.info("Enviando dados para fila do redis")
            self.client.lpush(settings.FILA_ERRO, json.dumps(dados))
        except Exception as e:
            logger.error(f"Erro ao inserir dado de falha na fila {e}")

class HttpFileDownloader(IFileDownload):
    def baixar_arquivo(self, url: str) -> bytes:
        logger.info("Baixando arquivo via URL")
        response = requests.get(url, timeout=10)
        response.raise_for_status() #Lança exceção se não for status 200
        return response.content
