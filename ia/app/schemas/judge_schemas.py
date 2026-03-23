from openai import BaseModel


class JudgeResponse(BaseModel):
    aprovado: bool
    motivo: str
    acao_sugerida: str
