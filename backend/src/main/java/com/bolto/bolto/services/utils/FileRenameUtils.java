package com.bolto.bolto.services.utils;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import com.bolto.bolto.domain.boleto.Boleto;
import com.bolto.bolto.domain.documento.Documento;

public class FileRenameUtils {
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static String sanitizarNome(String nome){
        if (nome == null) return "";

        // 1. Remove acentos (Ex: "João" vira "Joao")
        String normalizado = Normalizer.normalize(nome, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String semAcento = pattern.matcher(normalizado).replaceAll("");

        // 2. Remove caracteres especiais proibidos em arquivos (\ / : * ? " < > |)
        // Substitui por underline ou vazio
        return semAcento.replaceAll("[^a-zA-Z0-9 ._-]", "_");
    }

    public static String trocarPorUnderline(String texto) {
        if (texto == null) return "";
        texto = texto.replace(" ", "_");
        texto = texto.replace(".", "_");
        texto = texto.replace("-", "_");
        return texto;
    }

    /*
    A lógica é a seguinte: 
    1. O template é uma string que contém placeholders no formato {chave}. Ex: boleto_{data}
    2. Essa varivaies é uma lista de pares chave-valor que conterão os dados que serão usados para substituir os placeholders no template 
     */
    private static String processarTemplate(String template, Map<String, String> variveis){
        String nomeFinal = template;
        //O método transforma em um array do tipo [(chave, valor), ...]
        //Para cada par chave valor
        for (Map.Entry<String, String> entry : variveis.entrySet()){
            String placeHolder = "{" + entry.getKey() + "}"; //Acesso a chave e insere {}
            String valor = sanitizarNome(entry.getValue()); //Sanitiza o valor

            nomeFinal = nomeFinal.replaceAll(placeHolder, valor); //Substitui o placeholder pelo valor
        }
        return nomeFinal;
    }


    public static String gerarNomeArquivo(String template, Documento documento) {
        Map<String, String> variaveis = new HashMap<>();
        
        // Variáveis Comuns a todos (ID, Data Upload)
        variaveis.put("id", documento.getId().toString().substring(0, 8)); // ID curto
        
        // Estratégia para BOLETO
        // Adiciona as chaves em especifico no Map variaveis
        if (documento.getBoleto() != null) {
            Boleto b = documento.getBoleto();
            variaveis.put("tipo", "boleto");
            variaveis.put("entidade", b.getNomeBeneficiario()); // Quem recebe
            variaveis.put("valor", String.valueOf(b.getValorBoleto()));
            
            if (b.getDataVencimento() != null) {
                variaveis.put("data", b.getDataVencimento().format(DF));
            } else {
                variaveis.put("data", "sem_data");
            }
        } 
        // // Estratégia para COMPROVANTE
        // else if (documento.getComprovante() != null) {
        //     Comprovante c = documento.getComprovante();
        //     variaveis.put("tipo", "comprovante");
        //     variaveis.put("entidade", "pagamento"); // Ou extrair banco se tiver
        //     variaveis.put("valor", "00"); // Se tiver valor no comprovante, use aqui
            
        //     if (c.getDataPagamento() != null) {
        //         variaveis.put("data", c.getDataPagamento().format(DF));
        //     } else {
        //         variaveis.put("data", "sem_data");
        //     }
        // }
        // // Fallback (Documento genérico/desconhecido)
        else {
             variaveis.put("tipo", "doc");
             variaveis.put("entidade", "geral");
             variaveis.put("data", LocalDate.now().format(DF));
        }

        return processarTemplate(template, variaveis);
    }
}
