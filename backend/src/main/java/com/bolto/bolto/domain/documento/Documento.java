package com.bolto.bolto.domain.documento;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.bolto.bolto.domain.boleto.Boleto;
import com.bolto.bolto.domain.comprovante.Comprovante;
import com.bolto.bolto.domain.transacaoCredito.TransacaoCredito;
import com.bolto.bolto.domain.usuario.Usuario;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = Documento.TABLE_NAME)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Documento {
    private static final String TABLE_NAME = "documentos";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String urlArquivo;
    private LocalDateTime dataUpload;
    private String nomeArquivo;
    private String nomeModificado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = true)
    private TipoDocumento tipoDocumento;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_documento", nullable = false)
    private StatusDocumento statusDocumento;

    @Column(name = "nivelConfiancaSumarizacao", nullable = true)
    private Float nivelConfiancaSumarizacao;

    @Column(name = "creditosConsumidos", nullable = true)
    private Integer creditosConsumidos;

    @OneToMany(mappedBy = "documento", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TransacaoCredito> transacoes;

    @OneToOne(mappedBy = "documento")
    private Boleto boleto;

    @OneToOne(mappedBy = "documento")
    private Comprovante comprovante;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public void configurarSalvamentoInicial(String nomeArquivo, String urlArquivo, Usuario usuario,
            Integer creditosConsumidos) {
        this.nomeArquivo = nomeArquivo;
        this.urlArquivo = urlArquivo;
        this.dataUpload = LocalDateTime.now();
        this.usuario = usuario;
        this.statusDocumento = StatusDocumento.PENDENTE;
        this.creditosConsumidos = creditosConsumidos;
    }
}
