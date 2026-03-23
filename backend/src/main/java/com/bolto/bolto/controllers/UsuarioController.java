package com.bolto.bolto.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bolto.bolto.domain.usuario.RequestCadastroUsuarioDTO;
import com.bolto.bolto.domain.usuario.RequestPromoverUsuario;
import com.bolto.bolto.domain.usuario.ResponseUsuarioDTO;
import com.bolto.bolto.services.UsuarioServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/usuario")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioServices usuarioServices;

    @GetMapping("/")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<ResponseUsuarioDTO>> buscarUsuarios(@RequestParam(required = false) Boolean isAtivo){
        List<ResponseUsuarioDTO> usuario = this.usuarioServices.buscarUsuarios(isAtivo);
        return ResponseEntity.ok().body(usuario);
    }

    @PostMapping("/")
    //@PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ResponseUsuarioDTO> cadastrarUsuario(@Valid @RequestBody RequestCadastroUsuarioDTO dto){
        ResponseUsuarioDTO usuarioCriado = this.usuarioServices.cadastrarUsuario(dto);
        return ResponseEntity.ok().body(usuarioCriado);
    }

    // @PutMapping("/{id}")
    // //@PreAuthorize("hasRole('SUPER_ADMIN')")
    // public ResponseEntity<ResponseUsuarioDTO> alterarUsuario(@Valid @RequestBody RequestAtualizaUsuarioDTO dto, @PathVariable Long id){
    //     return ResponseEntity.ok(this.usuarioServices.alterarUsuario(id, dto));
    // }

    // @PutMapping("/adicionar-labs/")
    // @PreAuthorize("hasRole('SUPER_ADMIN')")
    // public ResponseEntity<Void> adicionarLaboratoriosAdministrados(@Valid @RequestBody RequestAdicionaUsuarioLaboratorioDTO dto){
    //     this.usuarioServices.adicionarLaboratoriosAdministrados(dto);
    //     return ResponseEntity.noContent().build();
    // }
    
    @PutMapping("/promover/")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> promoverUsuario(@Valid @RequestBody RequestPromoverUsuario dto){
        this.usuarioServices.alterarPermissaoUsuario(dto);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/status/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> alterarStatusUsuario(@PathVariable Long id){
        this.usuarioServices.alterarStatusAtivo(id);
        return ResponseEntity.noContent().build();
    }
}
