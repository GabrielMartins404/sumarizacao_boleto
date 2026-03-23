package com.bolto.bolto.domain.usuario;


public record ResponseUsuarioDTO(
    Long id,
    String email,
    Boolean isAtivo,
    PerfisUsuario perfilUsuario,
    Integer idPerfilUsuario
  
) {
    public static ResponseUsuarioDTO fromEntity(Usuario usuario) {
        return new ResponseUsuarioDTO(
            usuario.getId(),
            usuario.getEmail(),
            usuario.getIsAtivo(),
            usuario.getPerfilUsuario(),
            usuario.getPerfilUsuario().getCodigo()
        );
    }
}
