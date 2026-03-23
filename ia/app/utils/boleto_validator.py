import re
from datetime import date, timedelta

class BoletoValidator:
    DATA_BASE_1997 = date(1997, 10, 7)
    DATA_BASE_2025 = date(2025, 2, 22)

    @staticmethod
    def limpar_linha(linha: str) -> str:
        return re.sub(r'\D', '', linha)

    @staticmethod
    def modulo_10(numero: str) -> int:
        """Cálculo Módulo 10 (Padrão Febraban)."""
        soma = 0
        peso = 2
        for c in reversed(numero):
            parcial = int(c) * peso
            if parcial > 9:
                parcial = (parcial // 10) + (parcial % 10)
            soma += parcial
            peso = 1 if peso == 2 else 2
        
        resto = soma % 10
        dv = 0 if resto == 0 else 10 - resto
        return dv

    @staticmethod
    def modulo_11(numero: str) -> int:
        """Cálculo Módulo 11 (Padrão Arrecadação/Convênios)."""
        soma = 0
        peso = 2
        for c in reversed(numero):
            soma += int(c) * peso
            peso += 1
            if peso > 9:
                peso = 2
        
        resto = soma % 11
        if resto == 0 or resto == 1:
            return 0
        elif resto == 10:
            return 1 # Regra específica de alguns convênios, mas geralmente evita-se o 10
        else:
            return 11 - resto

    @classmethod
    def validar_bancario(cls, linha: str) -> bool:
        """Valida linha de 47 dígitos (Banco)."""
        blocos = [
            (linha[0:9], int(linha[9])),
            (linha[10:20], int(linha[20])),
            (linha[21:31], int(linha[31]))
        ]
        for corpo, dv in blocos:
            if cls.modulo_10(corpo) != dv:
                return False
        return True

    @classmethod
    def validar_arrecadacao(cls, linha: str) -> bool:
        """Valida linha de 48 dígitos (Água, Luz, Tel)."""
        # O 3º dígito define o módulo (6/7=Mod10, 8/9=Mod11)
        identificador_valor = linha[2]
        
        if identificador_valor in ['6', '7']:
            algoritmo = cls.modulo_10
        elif identificador_valor in ['8', '9']:
            algoritmo = cls.modulo_11
        else:
            return False # Tipo desconhecido

        # A linha é dividida em 4 blocos de 12 (11 dados + 1 DV)
        # Ex: 83640000001-1 33002555000-5 ...
        blocos = [
            (linha[0:11], int(linha[11])),
            (linha[12:23], int(linha[23])),
            (linha[24:35], int(linha[35])),
            (linha[36:47], int(linha[47]))
        ]

        for corpo, dv in blocos:
            if algoritmo(corpo) != dv:
                return False
        return True

    @classmethod
    def extrair_dados(cls, linha_digitavel: str):
        linha = cls.limpar_linha(linha_digitavel)
        tamanho = len(linha)

        if tamanho == 47:
            if not cls.validar_bancario(linha):
                return {"sucesso": False, "erro": "Dígitos verificadores inválidos (Bancário)."}
            
            # --- Extração Bancária ---
            valor_str = linha[-10:]
            valor = float(valor_str) / 100.0
            
            # Data
            fator = int(linha[-14:-10])
            vencimento = None
            if fator > 0:
                hoje = date.today()
                data_calculada = cls.DATA_BASE_1997 + timedelta(days=fator)
                if data_calculada < date(2025, 2, 21) and hoje > date(2025, 2, 21):
                    data_calculada = cls.DATA_BASE_2025 + timedelta(days=fator - 1000)
                vencimento = data_calculada

            return {
                "sucesso": True,
                "tipo": "Bancário",
                "valor": valor,
                "vencimento": vencimento,
                "linha_digitavel": linha
            }

        elif tamanho == 48:
            if not cls.validar_arrecadacao(linha):
                return {"sucesso": False, "erro": "Dígitos verificadores inválidos (Arrecadação)."}

            # --- Extração Arrecadação ---
            # Para ler o valor, precisamos reconstruir o código de barras (44 dígitos)
            # removendo os DVs (posições 11, 23, 35, 47 - índices base 0)
            barras_fake = linha[0:11] + linha[12:23] + linha[24:35] + linha[36:47]
            
            # O Valor geralmente está nas posições 4 a 15 (11 dígitos) desse código limpo
            # Valor em centavos
            valor_str = barras_fake[4:15]
            valor = float(valor_str) / 100.0

            return {
                "sucesso": True,
                "tipo": "Arrecadação",
                "valor": valor,
                "vencimento": None, # Arrecadação não tem data padrão no código
                "aviso": "Data deve ser obtida via OCR.",
                "linha_digitavel": linha
            }

        else:
            return {"sucesso": False, "erro": f"Tamanho inválido: {tamanho} (esperado 47 ou 48)."}