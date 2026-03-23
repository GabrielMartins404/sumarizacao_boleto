package com.bolto.bolto.domain.carteira;

import java.util.List;

import com.bolto.bolto.domain.transacaoCredito.TransacaoCredito;
import com.bolto.bolto.domain.usuario.Usuario;
import com.bolto.bolto.services.exceptions.BusinessRuleException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = Carteira.TABLE_NAME)
@Data
@EqualsAndHashCode(of = "id")
public class Carteira {
    public static final String TABLE_NAME = "carteira";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(nullable = false)
    private Integer saldoAtual;

    @Version // CRUCIAL para evitar concorrência
    private Integer version;

    @OneToOne
    private Usuario usuario;

    @OneToMany(mappedBy = "carteira")
    private List<TransacaoCredito> transacaoCreditos;

    // Principio DDD
    public void debitar(Integer valor) {
        if (valor == null || valor <= 0) {
            throw new BusinessRuleException("Valor de débito inválido");
        }
        if (this.saldoAtual < valor) {
            throw new BusinessRuleException("Saldo insuficiente na carteira");
        }
        this.saldoAtual -= valor;
    }

    public void creditar(Integer valor) {
        if (valor == null || valor <= 0) {
            throw new BusinessRuleException("Valor de crédito inválido");
        }
        this.saldoAtual += valor;
    }

}
