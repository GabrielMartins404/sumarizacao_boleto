
import json
import logging
import time

import redis

from app.core.config import settings
from app.infra.adapters import HttpFileDownloader, RedisQueueAdapter
from app.services.processamento_boleto_service import ProcessamentoDocumentoService

logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)
def iniciar():
    logger.info(f"Worker Iniciado. Conectando ao Redis em {settings.REDIS_HOST}...")

    queue_adapter = RedisQueueAdapter()
    http_download = HttpFileDownloader()

    service = ProcessamentoDocumentoService(
        downloader=http_download,
        queue_provider=queue_adapter
    )
    try:
        r = redis.Redis(host=settings.REDIS_HOST, port=settings.REDIS_PORT, db=settings.REDIS_DB)
        r.ping()
        logger.info("Conectado ao Redis com sucesso!")
    except Exception as e:
        logger.error(f"FATAL: Não foi possível conectar ao Redis: {e}")
        return

    while True:
        try:
            
            item = r.blpop([settings.FILA_DOCUMENTO], timeout=5)
            
            if item:
                _, dados_bytes = item #Aqui retprna o nome da fila e o conteúdo. Como o nome é inutil, uso _ para indicar que é algo descartável
                msg = json.loads(dados_bytes)
                documentoId = msg.get('documentoId')
                logger.info(f"\n[DOCUMENTO] Processando ID: {documentoId}")
                service.processar_mensagem_fila(msg)
                        
        except json.JSONDecodeError:
            logger.error("Erro: Mensagem com JSON inválido na fila. Ignorando.")
        except Exception as e:
            logger.exception(f"Erro não tratado no loop principal: {e}")
            time.sleep(2)

if __name__ == "__main__":
    iniciar()