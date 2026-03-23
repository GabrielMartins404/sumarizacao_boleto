package com.bolto.bolto.domain.comprovante;

import java.time.LocalDate;
import java.util.UUID;

import com.bolto.bolto.domain.boleto.Boleto;
import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.documento.StatusProcessamento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = Comprovante.TABLE_NAME)
@Data
@EqualsAndHashCode(of = "id")
public class Comprovante {
    public static final String TABLE_NAME = "comprovante";

    @Id
    private UUID id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "comprovante_id")
    private Documento documento;

    @Enumerated(EnumType.STRING)
    @Column(name = "statusProcessamento", nullable = true)
    private StatusProcessamento statusProcessamento;

    @Column(name = "nomePagador", nullable = true)
    private String nomePagador;

    @Column(name = "valorPago", nullable = true)
    private Float valorPago;

    @Column(name = "valorOriginal", nullable = true)
    private Float valorOriginal;

    @Column(name = "dataPagamento", nullable = true)
    private LocalDate dataPagamento;

    @Column(name = "dataVencimento", nullable = true)
    private LocalDate dataVencimento;

    @Column(name = "codigoBarras", length = 60, nullable = true)
    private String codigoBarras;

    @Column(name = "nomeBeneficiario", nullable = true)
    private String nomeBeneficiario;

    @Column(name = "cnpjBeneficiario", nullable = true)
    private String cnpjBeneficiario;

    @OneToOne(mappedBy = "comprovante")
    private Boleto boleto;

    public void atualizarDadosComprovante(ResponseIAComprovanteDTO dto, Documento documento) {
        // this.nomeModificado = dto.nomeModificao();
        this.statusProcessamento = StatusProcessamento.CONCLUIDO;
        this.nomePagador = dto.nomePagador();
        this.valorPago = dto.valorPago();
        this.valorOriginal = dto.valorOriginal();
        this.dataPagamento = dto.dataPagamento();
        this.dataVencimento = dto.dataVencimento();
        this.codigoBarras = dto.codigoBarras();
        this.nomeBeneficiario = dto.nomeBeneficiario();
        this.cnpjBeneficiario = dto.cnpjBeneficiario();
        this.documento = documento;
    }

}
