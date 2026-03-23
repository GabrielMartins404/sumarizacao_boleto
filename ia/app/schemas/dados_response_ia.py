from datetime import date
from typing import Optional

from pydantic import BaseModel

from app.schemas.boleto_schemas import BoletoCreate, DadosSemanticosSchema
from app.schemas.comprovante_schema import ComprovanteSchema


class DadosIniciaisSchema:
    transacao_id: int
    documento_id: int
    url_minio: str
    nome_arquivo: str
    file_content: bytes

    def __init__(self, transacao_id: int, documento_id: int, url_minio: str, nome_arquivo: str, file_content: bytes):
        self.transacao_id = transacao_id
        self.documento_id = documento_id
        self.url_minio = url_minio
        self.nome_arquivo = nome_arquivo
        self.file_content = file_content


class BoletoResponse(BaseModel):
    numeroBoleto: Optional[str] 
    valorBoleto: Optional[float] 
    codigoBarras: Optional[str] 
    dataVencimento: Optional[date] 
    dataDocumento: Optional[date] 
    observacao: Optional[str] 
    queryText: Optional[str] 
    # Campos achatados (Flattened) para facilitar pro Spring
    nomeBeneficiario: Optional[str] 
    cpfCnpjBeneficiario: Optional[str] 
    isPessoaFisica: Optional[bool] 
    enderecoBeneficiario: Optional[str]

    
    @classmethod
    def gerar_boleto_response(cls, boleto_schema: BoletoCreate, dados_semanticos: DadosSemanticosSchema):
        return cls(
            numeroBoleto=boleto_schema.numero_documento,
            valorBoleto=boleto_schema.valor_boleto,
            codigoBarras=boleto_schema.codigo_barras,
            dataVencimento=boleto_schema.data_vencimento,
            dataDocumento=boleto_schema.data_documento,
            observacao=dados_semanticos.resumo_para_vetor,
            queryText = (
                f"Categoria: {dados_semanticos.categoria_macro}. "
                f"Ramo: {dados_semanticos.atividade_beneficiario}. "
                f"Descrição: {dados_semanticos.resumo_para_vetor}"
            ),
            # Acesso Aninhado:
            nomeBeneficiario=boleto_schema.beneficiario.nome if boleto_schema.beneficiario else None,
            cpfCnpjBeneficiario=boleto_schema.beneficiario.cpf_cnpj if boleto_schema.beneficiario else None,
            isPessoaFisica=(boleto_schema.beneficiario.tipo == "PF") if boleto_schema.beneficiario and boleto_schema.beneficiario.tipo else None,
            enderecoBeneficiario=boleto_schema.beneficiario.endereco if boleto_schema.beneficiario else None
        )


class ComprovanteResponse(BaseModel):
    nomePagador: Optional[str] 
    valorPago: Optional[float] 
    valorOriginal: Optional[float] 
    dataPagamento: Optional[date] 
    dataVencimento: Optional[date] 
    codigoBarras: Optional[str] 
    nomeBeneficiario: Optional[str] 
    cnpjBeneficiario: Optional[str]

    @classmethod
    def gerar_comprovante_response(cls, comprovante: ComprovanteSchema):
        return cls(
            nomePagador = comprovante.nome_pagador,
            valorPago = comprovante.valor_pago,
            valorOriginal = comprovante.valor_original,
            dataPagamento = comprovante.data_pagamento,
            dataVencimento = comprovante.data_vencimento,
            codigoBarras = comprovante.codigo_barras,
            nomeBeneficiario = comprovante.nome_beneficiario,
            cnpjBeneficiario = comprovante.cnpj_beneficiario
        )