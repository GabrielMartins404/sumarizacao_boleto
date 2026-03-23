package com.bolto.bolto.domain.usuario;

public record ResponseLoginDTO(String token) {
    public static ResponseLoginDTO returnToken(String token){
        return new ResponseLoginDTO(token);
    }
}
