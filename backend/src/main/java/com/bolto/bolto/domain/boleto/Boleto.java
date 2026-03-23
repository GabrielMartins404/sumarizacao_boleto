package com.bolto.bolto.domain.boleto;

import java.time.LocalDate;
import java.util.UUID;

import com.bolto.bolto.domain.beneficiario.Beneficiario;
import com.bolto.bolto.domain.comprovante.Comprovante;
import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.domain.documento.StatusProcessamento;
import com.bolto.bolto.domain.subPlanosContas.SubPlanoConta;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = Boleto.TABLE_NAME)
@Data
@EqualsAndHashCode(of = "id")
public class Boleto {
    public static final String TABLE_NAME = "boleto";

    @Id
    private UUID id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "boleto_id")
    private Documento documento;

    @Enumerated(EnumType.STRING)
    @Column(name = "statusProcessamento", nullable = true)
    private StatusProcessamento statusProcessamento;

    @Enumerated(EnumType.STRING)
    @Column(name = "statusPagamento", nullable = true)
    private StatusPagamento statusPagamento;

    @Column(name = "numeroBoleto", length = 35, nullable = true)
    private String numeroBoleto;

    @Column(name = "valorBoleto", nullable = true)
    private Float valorBoleto;

    @Column(name = "codigoBarras", length = 60, nullable = true)
    private String codigoBarras;

    @Column(name = "dataDocumento", nullable = true)
    private LocalDate dataDocumento;

    @Column(name = "observacao", nullable = true, columnDefinition = "TEXT")
    private String observacao;

    @Column(name = "dataVencimento", nullable = true)
    private LocalDate dataVencimento;

    @Column(name = "dataPagamento", nullable = true)
    private LocalDate dataPagamento;

    @Column(name = "nomeBeneficiario", nullable = true)
    private String nomeBeneficiario;

    @Column(name = "cpfCnpjBeneficiario", nullable = true)
    private String cpfCnpjBeneficiario;

    @Column(name = "enderecoBeneficiario", nullable = true)
    private String enderecoBeneficiario;

    @Column(name = "isPessoaFisicaBeneficiario", columnDefinition = "BOOLEAN DEFAULT TRUE", nullable = true)
    private Boolean isPessoaFisicaBeneficiario = true;

    @Column(name = "nivelConfiancaSumarizacao", nullable = true)
    private LocalDate nivelConfiancaSumarizacao;

    @ManyToOne
    @JoinColumn(name = "beneficiario", nullable = true)
    private Beneficiario beneficiario;

    @ManyToOne
    @JoinColumn(name = "subPlanoConta", nullable = true)
    private SubPlanoConta subPlanoConta;

    @OneToOne
    @JoinColumn(name = "comprovante_id", nullable = true)
    private Comprovante comprovante;

    public void atualizarDadosBoleto(ResponseIABoletoDTO dto, Documento documento) {
        // this.nomeModificado = dto.nomeModificao();
        this.statusProcessamento = StatusProcessamento.CONCLUIDO;
        this.numeroBoleto = dto.numeroBoleto();
        this.valorBoleto = dto.valorBoleto();
        this.codigoBarras = dto.codigoBarras();
        this.dataDocumento = dto.dataDocumento();
        this.dataVencimento = dto.dataVencimento();
        this.observacao = dto.observacao();
        this.statusPagamento = StatusPagamento.EM_ABERTO;
        // this.nivelConfiancaSumarizacao = dto.nivelConfianca();
        this.nomeBeneficiario = dto.nomeBeneficiario();
        this.cpfCnpjBeneficiario = dto.cpfCnpjBeneficiario();
        this.enderecoBeneficiario = dto.enderecoBeneficiario();
        this.isPessoaFisicaBeneficiario = dto.isPessoaFisica();
        this.documento = documento;
    }

}
