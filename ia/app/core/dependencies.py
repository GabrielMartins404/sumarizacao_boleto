from functools import lru_cache

from dotenv import load_dotenv
from langchain_openai import ChatOpenAI
from langchain_openai.embeddings import OpenAIEmbeddings

from app.schemas.boleto_schemas import (
    BoletoCreate,
    DadosSemanticosSchema,
    LinhaDigitavelSchema,
    ValorSchema,
)
from app.schemas.comprovante_schema import ComprovanteSchema
from app.schemas.documento_schema import DocumentoSchema

load_dotenv()

@lru_cache(maxsize=1)
def get_base_llm() -> ChatOpenAI:
    return ChatOpenAI(
        model="gpt-4o-mini",
        temperature=0,
        timeout=30.0,
        max_retries=2
    )

@lru_cache
def get_classificar_llm():
    llm = get_base_llm()
    return llm.with_structured_output(DocumentoSchema)

@lru_cache(maxsize=1)
def get_embeddings() -> OpenAIEmbeddings:
    """
    Retorna o modelo de Embeddings.
    """
    return OpenAIEmbeddings(
        model="text-embedding-3-small",
        timeout=15.0 # Embeddings são mais rápidos, timeout menor
    )

@lru_cache(maxsize=1)
def get_comprovante_llm():
    llm = get_base_llm()
    return llm.with_structured_output(ComprovanteSchema)

@lru_cache(maxsize=1)
def get_boleto_llm():
    llm = get_base_llm()
    return llm.with_structured_output(BoletoCreate)

@lru_cache(maxsize=1)
def get_semantic_boleto_llm():
    llm = get_base_llm()
    return llm.with_structured_output(DadosSemanticosSchema)

@lru_cache(maxsize=1)
def get_valor_llm():
    llm = get_base_llm()
    return llm.with_structured_output(ValorSchema)

@lru_cache(maxsize=1)
def get_linha_digitavel_llm():
    llm = get_base_llm()
    return llm.with_structured_output(LinhaDigitavelSchema)