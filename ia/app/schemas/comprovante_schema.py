from typing import Optional
from datetime import date
from pydantic import BaseModel, Field

class ComprovanteSchema(BaseModel):
    nome_pagador: Optional[str] = Field(
        description=(
            "Nome completo da pessoa física ou jurídica que realizou o pagamento, "
            "identificada no comprovante como 'De' ou 'Pagador'. "
            "Exemplo: 'Gabriel Martins Costa'."
        )
    )
    
    valor_pago: Optional[float] = Field(
        description=(
            "Valor efetivamente pago na transação, conforme exibido no comprovante "
            "na seção 'Valor' ou 'Valor pago'. Deve refletir o montante liquidado, "
            "incluindo possíveis juros ou encargos, se houver."
        )
    )

    valor_original: Optional[float] = Field(
        description=(
            "Valor original do boleto antes do pagamento, conforme indicado no "
            "campo 'Valor do boleto' ou 'Valor total do boleto' no comprovante. "
            "Em pagamentos sem juros ou multa, normalmente é igual ao valor pago."
        )
    )
    
    data_pagamento: Optional[date] = Field(
        description=(
            "Data em que o pagamento foi realizado com sucesso, extraída do topo "
            "do comprovante, geralmente acompanhada do horário da transação. "
            "Extraia a data no formato AAAA-MM-DD."
        )
    )

    data_vencimento: Optional[date] = Field(
        description=(
            "Data de vencimento original do boleto, conforme informada no campo "
            "'Data de vencimento' do comprovante. Representa o prazo limite "
            "estabelecido pelo emissor do boleto."
            "Extraia a data no formato AAAA-MM-DD."
        )
    )

    codigo_barras: Optional[str] = Field(
        description=(
            "Código de barras ou linha digitável completa do boleto, composta por "
            "uma sequência numérica longa, geralmente dividida em blocos. "
            "Esse é o identificador mais confiável para vinculação do pagamento "
            "ao boleto cadastrado."
        )
    )

    nome_beneficiario: Optional[str] = Field(
        description=(
            "Nome ou razão social do beneficiário do pagamento, identificado no "
            "comprovante como 'Para' ou 'Beneficiário'. Corresponde ao emissor "
            "do boleto que recebeu o valor pago."
        )
    )

    cnpj_beneficiario: Optional[str] = Field(
        description=(
            "CNPJ do beneficiário (cedente) do boleto, conforme exibido logo abaixo "
            "do nome ou razão social no comprovante. Deve conter apenas números, "
            "sem formatação, quando possível."
        )
    )
