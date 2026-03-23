package com.bolto.bolto.domain.usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.bolto.bolto.domain.beneficiario.Beneficiario;
import com.bolto.bolto.domain.carteira.Carteira;
import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.documento.TipoDocumento;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@Entity
@Table(name = Usuario.TABLE_NAME)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {
    public static final String TABLE_NAME = "usuario";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(name = "email", nullable = false, unique = true)
    @Size(max = 255, message = "O email do usuário não deve ultrapassar 255 caracteres")
    @NotBlank(message = "O email do usuário não pode ser nem vazio ou nulo")
    @Email(message = "O email do usuário precisa ser válido")
    private String email;

    @Column(name = "senha", nullable = true)
    private String senha;

    @Column(name = "nome", nullable = false, unique = true)
    @Size(max = 255, message = "O nome do usuário não deve ultrapassar 255 caracteres")
    @NotBlank(message = "O nome do usuário não pode ser nem vazio ou nulo")
    private String nome;

    @Column(name = "cadastroOrigem", nullable = true)
    private String cadastroOrigem;

    // CPF ou CNPJ
    @Column(length = 14, nullable = true)
    private String documento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipoDocumento", nullable = true)
    private TipoDocumento tipoDocumento;

    @Column(name = "gatewayCustomerId")
    private String gatewayCustomerId;

    @Column(name = "isAtivo", columnDefinition = "BOOLEAN DEFAULT TRUE", nullable = false)
    private Boolean isAtivo = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "perfilUsuario", nullable = false)
    private PerfisUsuario perfilUsuario;

    @Column(name = "isVerificado", columnDefinition = "BOOLEAN DEFAULT FALSE", nullable = false)
    private Boolean isVerificado = false;

    @CreationTimestamp
    private LocalDateTime dataCriacao;

    @UpdateTimestamp
    private LocalDateTime dataAtualizacao;

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Carteira carteira;

    @OneToMany(mappedBy = "usuario")
    private List<Documento> documentos = new ArrayList<>();

    @OneToMany(mappedBy = "usuario")
    private List<Beneficiario> beneficiarios = new ArrayList<>();

    @PrePersist
    public void preCadastrarCarteira() {
        // Verifica se já não tem uma carteira (por segurança)
        if (this.carteira == null) {
            // Cria a carteira automaticamente
            Carteira novaCarteira = new Carteira();

            // Faz a ligação bidirecional
            novaCarteira.setUsuario(this); // A carteira conhece o dono
            this.setCarteira(novaCarteira); // O dono conhece a carteira

            // Define saldo inicial (ex: bônus de boas vindas)
            novaCarteira.setSaldoAtual(0);
        }
    }

    public void prepararCadastro(RequestCadastroUsuarioDTO dto, String senhaCriptografada) {
        this.email = dto.email();
        this.senha = senhaCriptografada;
        this.nome = dto.nome();
        this.perfilUsuario = PerfisUsuario.COMUM;
        this.isAtivo = true;
        this.isVerificado = false;
    }

    public void prepararCadastroGoogle(String email, String nome) {
        this.email = email;
        this.nome = nome;
        this.perfilUsuario = PerfisUsuario.COMUM;
        this.isAtivo = true;
        this.isVerificado = true;
        this.cadastroOrigem = "GOOGLE";
        this.senha = null;
    }
}
