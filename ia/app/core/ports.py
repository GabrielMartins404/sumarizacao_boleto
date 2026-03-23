from typing import Protocol

from app.schemas.documento_schema import DocumentoResponseSchema, ErroResponseSchema


class IQueueProvider(Protocol):
    def enviar_sucesso(self, dados: DocumentoResponseSchema) -> None: ...
    def enviar_erro(self, dados: ErroResponseSchema) -> None: ...

class IFileDownload(Protocol):
    def baixar_arquivo(self, url: str) -> bytes: ...
