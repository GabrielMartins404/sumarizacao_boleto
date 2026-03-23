package com.bolto.bolto.domain.documento;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
@AllArgsConstructor
@Getter
public enum StatusProcessamento {
    PROCESSANDO(0,"PROCESSANDO"),
    CONCLUIDO(1,"CONCLUIDO"),
    DUPLICADO(2,"DUPLICADO"),
    ERRO(3,"ERRO");

    private Integer codigo;
    private String descricao;

    public static StatusProcessamento getStatus(String statusProcessamento){
        if(Objects.isNull(statusProcessamento)){
            return null;
        }

        for(StatusProcessamento status : StatusProcessamento.values()){
            if(statusProcessamento.equals(status.descricao)){
                return status;
            }
        }

        throw new IllegalArgumentException("Perfil "+ statusProcessamento+" de usuário inválido");
    }

    public static StatusProcessamento getStatus(Integer codigo) {
        if (Objects.isNull(codigo)) {
            return null;
        }

        for (StatusProcessamento status : StatusProcessamento.values()) {
            if (status.getCodigo().equals(codigo)) {
                return status;
            }
        }

        throw new IllegalArgumentException("Código de perfil " + codigo + " inválido");
    }
}
