package com.bolto.bolto.domain.usuario.verificationToken;

import com.bolto.bolto.domain.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private LocalDateTime expiraEm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    
    // Para saber se é um token de verificação ou de reset de senha
    @Enumerated(EnumType.STRING)
    private TokenTipo tipo; 

    public VerificationToken(String token, Usuario usuario, TokenTipo tipo, int minutosParaExpirar) {
        this.token = token;
        this.usuario = usuario;
        this.tipo = tipo;
        this.expiraEm = LocalDateTime.now().plusMinutes(minutosParaExpirar);
    }
}
