package com.bolto.bolto.domain.usuario;

public record ResponseUsuarioAuthDTO(
    Long id,
    String email,
    String nome,
    Boolean isAtivo,
    PerfisUsuario perfilUsuario,
    Integer idPerfilUsuario
) {
    public static ResponseUsuarioAuthDTO fromEntity(Usuario usuario) {
            
        return new ResponseUsuarioAuthDTO(
            usuario.getId(),
            usuario.getEmail(),
            usuario.getNome(),
            usuario.getIsAtivo(),
            usuario.getPerfilUsuario(),
            usuario.getPerfilUsuario().getCodigo()
        );
    }
}
