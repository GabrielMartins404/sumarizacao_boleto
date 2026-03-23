package com.bolto.bolto.services.interfaces;

import java.util.List;
import com.bolto.bolto.domain.usuario.RequestCadastroUsuarioDTO;
import com.bolto.bolto.domain.usuario.RequestPromoverUsuario;
import com.bolto.bolto.domain.usuario.ResponseUsuarioDTO;
import com.bolto.bolto.domain.usuario.Usuario;

import lombok.NonNull;

public interface IUsuarioServices {
    Usuario buscarUsuarioPorId(@NonNull Long id);
    List<ResponseUsuarioDTO> buscarUsuarios(Boolean isAtivo);
    ResponseUsuarioDTO cadastrarUsuario(RequestCadastroUsuarioDTO dto);
    void alterarSenha(Long id, String senhaAntiga, String senhaNova);
    void alterarPermissaoUsuario(RequestPromoverUsuario dto);
    void alterarStatusAtivo(Long id);
    void reenviarEmailVerificacao(String email);
    Usuario buscarUsuarioLogado();
}
