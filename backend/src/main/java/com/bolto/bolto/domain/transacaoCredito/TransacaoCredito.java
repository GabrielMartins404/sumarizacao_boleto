package com.bolto.bolto.domain.transacaoCredito;

import java.time.LocalDateTime;

import com.bolto.bolto.domain.carteira.Carteira;
import com.bolto.bolto.domain.documento.Documento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = TransacaoCredito.TABLE_NAME)
@Data
@EqualsAndHashCode(of = "id")
public class TransacaoCredito {
    public static final String TABLE_NAME = "transacaoCredito";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "carteira", nullable = false)
    private Carteira carteira;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipoTransacao", nullable = false)
    private TipoTransacao tipoTransacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "statusTransacao", nullable = false)
    private StatusTransacao statusTransacao;

    @Column(name = "quantidade", nullable = false)
    private Integer quantidade;

    @Column(name = "quantidadeAnterior", nullable = false)
    private Integer quantidadeAnterior;

    @Column(name = "quantidadePosterior", nullable = false)
    private Integer quantidadePosterior;

    @Column(name = "descricao", nullable = false)
    private String descricao;

    @ManyToOne
    @JoinColumn(name = "documento", nullable = true)
    private Documento documento;

    @Column(name = "dataHora", nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    @Column(name = "referencia_externa_id")
    private String referenciaExternaId;

    public void registrar(
            Carteira carteira,
            Integer valor,
            TipoTransacao tipo,
            String descricaoPersonalizada,
            StatusTransacao status,
            String referenciaExterna,
            Documento documento
        ) {
        this.carteira = carteira;
        this.quantidadeAnterior = carteira.getSaldoAtual();
        this.quantidadePosterior = carteira.getSaldoAtual() + valor;
        this.quantidade = valor;
        this.tipoTransacao = tipo;
        this.descricao = descricaoPersonalizada;
        this.dataHora = LocalDateTime.now();
        this.statusTransacao = status;
        this.referenciaExternaId = referenciaExterna;
        this.documento = documento;
    }

    public void estornar(Carteira carteira, TransacaoCredito transacaoOriginal, String motivo) {
        this.carteira = carteira;
        this.quantidadeAnterior = carteira.getSaldoAtual();
        this.quantidadePosterior = carteira.getSaldoAtual() + transacaoOriginal.getQuantidade();
        this.quantidade = transacaoOriginal.getQuantidade();
        this.statusTransacao = StatusTransacao.CONCLUIDO;
        this.tipoTransacao = TipoTransacao.ESTORNO_POR_ERRO;
        this.descricao = motivo;
        this.referenciaExternaId = transacaoOriginal.getReferenciaExternaId();
        this.dataHora = LocalDateTime.now();
        this.documento = transacaoOriginal.getDocumento();
    }
}
