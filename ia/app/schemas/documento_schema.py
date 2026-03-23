from enum import Enum

from pydantic import BaseModel, Field


class TipoDocumento(str, Enum):
    BOLETO = "BOLETO"
    COMPROVANTE = "COMPROVANTE"
    INDETERMINADO = "INDETERMINADO"


class DocumentoSchema(BaseModel):
    tipo_documento: TipoDocumento = Field(
        description=(
            "Tipo do documento enviado pelo usuário. "
            "Deve ser 'BOLETO' quando o arquivo representar um título de cobrança "
            "ainda não pago, ou 'COMPROVANTE' quando representar a confirmação "
            "de um pagamento já realizado."
            "Quando não for possível classificar em nenhuma das opções acima, informe como 'INDETERMINADO'"
        )
    )

class DocumentoResponseSchema(BaseModel):
    documentoId: str
    transacaoId: int
    tipoDocumento: TipoDocumento
    nivelConfianca: float
    dados: dict

class ErroResponseSchema(BaseModel):
    transacaoId: int
    documentoId: str
