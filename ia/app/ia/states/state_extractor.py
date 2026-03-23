from typing import Optional, TypedDict

from app.schemas.boleto_schemas import BoletoCreate, DadosSemanticosSchema
from app.schemas.comprovante_schema import ComprovanteSchema


class GraphState(TypedDict):
    #Dados que o grafo terá acesso
    caminho_arquivo: str

    #Processamento interno
    text_content: Optional[str] #Texto bruto extraido
    image_base64: Optional[str]
    
    #Tipo do documento enviado
    tipo_documento: Optional[str]

    #Output da IA pra boletos
    dados_extraidos: Optional[BoletoCreate]
    dados_semanticos: Optional[DadosSemanticosSchema]
    
    #Junção dos dados de extração e semânticos
    query_text: Optional[str]
    
    #Output da IA pra boletos
    dados_comprovante: Optional[ComprovanteSchema]
    
    #Controle de qualidade
    status: str
    nivel_confianca: float
    erro_auditoria: str
    tentativas: int
