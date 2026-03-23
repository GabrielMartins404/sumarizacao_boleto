import os
from pathlib import Path

from pydantic_settings import BaseSettings

ROOT_DIR = Path(__file__).resolve().parent.parent.parent
ENV_PATH = os.path.join(ROOT_DIR, ".env")

class Settings(BaseSettings):
    FILA_DOCUMENTO: str = "documentos:fila_processamento"
    OPENAI_API_KEY: str
    REDIS_HOST: str = "192.168.0.109"
    REDIS_PORT: int = 6379
    REDIS_DB: int = 0
    FILA_SUCESSO: str = "fila:sucesso"
    FILA_ERRO: str = "fila:erro"

    # Configs Gerais
    UPLOAD_DIR: str = "uploads"

    class Config:
        env_file = ".env"

settings = Settings()