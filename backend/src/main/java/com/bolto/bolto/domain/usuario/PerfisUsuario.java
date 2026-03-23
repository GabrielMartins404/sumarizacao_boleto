package com.bolto.bolto.domain.usuario;

import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Getter;
@AllArgsConstructor
@Getter
public enum PerfisUsuario {
    COMUM(0,"COMUM"),
    BOLSISTA(1,"BOLSISTA"),
    COORDENADOR(2,"COORDENADOR"),
    SUPER_ADMIN(3, "SUPER_ADMIN");

    private Integer codigo;
    private String descricao;

    public static PerfisUsuario tipoPerfil(String perfilUsuario){
        if(Objects.isNull(perfilUsuario)){
            return null;
        }

        for(PerfisUsuario perfil : PerfisUsuario.values()){
            if(perfilUsuario.equals(perfil.descricao)){
                return perfil;
            }
        }

        throw new IllegalArgumentException("Perfil "+ perfilUsuario+" de usuário inválido");
    }

    public static PerfisUsuario getPerfil(Integer codigo) {
        if (Objects.isNull(codigo)) {
            return null;
        }

        for (PerfisUsuario perfil : PerfisUsuario.values()) {
            if (perfil.getCodigo().equals(codigo)) {
                return perfil;
            }
        }

        throw new IllegalArgumentException("Código de perfil " + codigo + " inválido");
    }
}
