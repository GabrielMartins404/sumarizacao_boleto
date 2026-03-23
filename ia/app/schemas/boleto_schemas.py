import re
import uuid
from datetime import date
from enum import Enum
from typing import Optional

from pydantic import BaseModel, Field, field_validator


class TipoPessoa(str, Enum):
    PESSOA_FISICA = "PF"
    PESSOA_JURIDICA = "PJ"

class LinhaDigitavelSchema(BaseModel):
    linha_digitavel: Optional[str] = Field(None, description="A linha digitável numérica (código de barras). Geralmente tem entre 44 e 48 dígitos. Pode conter espaços ou pontos, mas extraia TUDO.")

class ValorSchema(BaseModel):
    valor_boleto: Optional[float] = Field(None, description="Valor total do documento")


class BeneficiarioSchema(BaseModel):
    nome: Optional[str] = Field(None, description="Razão Social ou Nome do Beneficiário (Cedente)")
    cpf_cnpj: Optional[str] = Field(None, description="CPF ou CNPJ apenas números")
    tipo: Optional[TipoPessoa] = Field(None, description="PF se 11 dígitos, PJ se 14 dígitos")
    endereco: Optional[str] = Field(None, description="Endereço completo se houver")

class PagadorSchema(BaseModel):
    nome: Optional[str] = Field(None, description="Nome do Pagador (Sacado/Cliente)")
    endereco: Optional[str] = Field(None, description="Endereço do pagador se houver")

class BoletoCreate(BaseModel):
    numero_documento: Optional[str] = Field(None, description="Número do documento.")
    valor_boleto: Optional[float] = Field(None, description="Valor total do documento")
    codigo_barras: Optional[str] = Field(None, description="A linha digitável numérica (código de barras). Geralmente tem entre 44 e 48 dígitos. Pode conter espaços ou pontos, mas extraia TUDO.")
    data_vencimento: Optional[date] = Field(None, description="Data de vencimento YYYY-MM-DD")
    data_documento: Optional[date] = Field(None, description="Data de emissão do documento")

    @field_validator("codigo_barras")
    @classmethod
    def validar_codigo_barras(cls, v: str | None) -> str | None:
        if not v:
            return None
        
        limpo = re.sub(r'[^0-9]', '', v)

        # 44 dígitos = Código de barras puro (leitor)
        # 47 dígitos = Linha digitável de boleto bancário
        # 48 dígitos = Linha digitável de conta de consumo (água/luz)
        tamanhos_validos = [44, 47, 48]

        if len(limpo) not in tamanhos_validos:
            print(f"AVISO: Código de barras com tamanho estranho: {len(limpo)}")
            return limpo
        
        return limpo
    beneficiario: BeneficiarioSchema = Field(default_factory=BeneficiarioSchema)
    pagador: PagadorSchema = Field(default_factory=PagadorSchema)
    documento_id: uuid.UUID
    beneficiario_id: Optional[uuid.UUID] = None

    class Config:
        from_attributes = True

class DadosSemanticosSchema(BaseModel):
    atividade_beneficiario: str = Field(
        description="Qual é o ramo de atuação da empresa que emitiu o boleto? Ex: 'Seguradora', 'Provedor de Internet', 'Escritório de Advocacia', 'Comércio de Eletrônicos'."
    )
    
    resumo_para_vetor: str = Field(
        description="Uma frase densa e rica semanticamente descrevendo a despesa, proibido usar termos genéricos sozinhos. Deve combinar o beneficiário com o serviço real. Ex: 'Mensalidade de Proteção Veicular e Rastreamento da Associação XYZ'."
    )
    
    categoria_macro: str = Field(
        description="A categoria de alto nível. Opções: [Veículos, TI/Software, Impostos, Pessoal, Infraestrutura, Marketing, Financeiro, Jurídico]."
    )
