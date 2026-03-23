package com.bolto.bolto.domain.beneficiario;

import java.util.List;

import com.bolto.bolto.domain.boleto.Boleto;
import com.bolto.bolto.domain.usuario.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = Beneficiario.TABLE_NAME)
@Data
@EqualsAndHashCode(of = "id")
public class Beneficiario {
    public static final String TABLE_NAME = "beneficiario";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(name = "nome", nullable = true)
    private String nome;

    @Column(name = "cpfCnpj", nullable = true, unique = true)
    private String cpfCnpj;

    @Column(name = "endereco", nullable = true)
    private String endereco;

    @Column(name = "isPessoaFisica", columnDefinition = "BOOLEAN DEFAULT FALSE",nullable = true)
    private Boolean isPessoaFisica = false;

    @Column(name = "email", nullable = true)
    private String email;

    @Column(name = "telefone", nullable = true)
    private String telefone;

    @OneToMany(mappedBy = "beneficiario")
    private List<Boleto> boletos;

    @ManyToOne
    @JoinColumn(name = "usuario", nullable = false)
    private Usuario usuario;

    public void configurarCadastroBeneficiario(RequestBeneficiarioDTO dto, Usuario usuario){
        this.setNome(dto.nome());
        this.setCpfCnpj(dto.cpfCnpj());
        this.setEndereco(dto.endereco());
        this.setIsPessoaFisica(dto.isPessoaFisica());
        this.setEmail(dto.email());
        this.setTelefone(dto.telefone());
        this.setUsuario(usuario);
    }
}
