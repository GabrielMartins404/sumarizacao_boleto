package com.bolto.bolto.controllers;

import com.bolto.bolto.domain.usuario.RequestLoginDTO;
import com.bolto.bolto.domain.usuario.ResponseUsuarioAuthDTO;
import com.bolto.bolto.services.AuthServices;
import com.bolto.bolto.services.UsuarioServices;


import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// DTOs para requisição e resposta de login

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthServices authServices;
    private final UsuarioServices usuarioServices;

    @PostMapping("/")
    public ResponseEntity<?> login(@RequestBody RequestLoginDTO loginRequest) {
        return ResponseEntity.ok(authServices.autenticar(loginRequest));
    }

    @PostMapping("/google")
    public ResponseEntity<?> loginComGoogle(@RequestBody String token) {
        // O retorno é o JWT da SUA aplicação, igualzinho ao login com senha
        return ResponseEntity.ok(authServices.autenticarUsuarioGoogle(token));
    }

    @GetMapping("/me")
    public ResponseEntity<ResponseUsuarioAuthDTO> getAuthenticatedUser(Authentication authentication) {
        return ResponseEntity.ok(authServices.getAuthenticatedUser(authentication));
    }

    @PostMapping("/verificar-email")
    public ResponseEntity<String> verificarEmail(@RequestParam("token") String tokenString) {
        return ResponseEntity.ok(authServices.verificarEmail(tokenString));
    }

    // 6. Solicitação de Reset de Senha

    @PostMapping("/solicitar-reset-senha")
    public ResponseEntity<String> solicitarResetSenha(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        // Sempre retorne 200 OK para evitar "enumeração de usuários"
        return ResponseEntity.ok(authServices.solicitarResetSenha(email));
    }

    @PostMapping("/resetar-senha")
    public ResponseEntity<String> resetarSenha(@RequestParam("token") String tokenString, @RequestBody Map<String, String> body) {
                
        String novaSenha = body.get("novaSenha");

        return ResponseEntity.ok(authServices.resetarSenha(tokenString, novaSenha));
    }

    @PostMapping("/reenviar-verificacao")
    public ResponseEntity<String> reenviarEmailVerificacao(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        
        usuarioServices.reenviarEmailVerificacao(email);

        // A resposta é sempre a mesma, por segurança (evitar enumeração de usuários)
        return ResponseEntity.ok("Se uma conta não verificada com este e-mail existir, um novo link de verificação será enviado.");
    }

    @GetMapping("/debug-permissoes")
    public ResponseEntity<Map<String, Object>> debugPermissoes(Authentication authentication) {
        Map<String, Object> debug = new HashMap<>();
        
        // 1. Quem é o usuário?
        debug.put("usuario", authentication.getName());
        
        // 2. Quais permissões (authorities) o Spring carregou para ele?
        // Aqui veremos se está "ROLE_SUPER_ADMIN", "SUPER_ADMIN", "ROLE_ROLE_..." etc.
        debug.put("permissoes_carregadas", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList());
                
        // 3. Teste manual do perfil
        boolean isSuperAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN"));
        debug.put("eh_super_admin_manual", isSuperAdmin);

        return ResponseEntity.ok(debug);
    }
}