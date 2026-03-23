package com.bolto.bolto.domain.subPlanosContas;

import java.util.List;

import com.bolto.bolto.domain.boleto.Boleto;
import com.bolto.bolto.domain.planosContas.PlanoConta;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
@Table(name = SubPlanoConta.TABLE_NAME)
@Data
@EqualsAndHashCode(of = "id")
public class SubPlanoConta {
    public static final String TABLE_NAME = "subPlanoContas";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;

    @Column(name = "codigo", length = 20, nullable = false)
    private String codigo;

    @Column(name = "descricao", length = 255, nullable = false)
    private String descricao;

    @Column(columnDefinition = "TEXT")
    private String descricaoSemantica;

    @JdbcTypeCode(SqlTypes.VECTOR)
    @Column(name = "embedding", columnDefinition = "vector(1536)")
    private float[] embedding;

    @ManyToOne
    @JoinColumn(name = "planoConta", nullable = false)
    private PlanoConta planoConta;

    @OneToMany(mappedBy = "subPlanoConta")
    private List<Boleto> boletos;

    public void configurarCadastroSubPlanoConta(RequestSubPlanoContaDTO dto, PlanoConta planoConta) {
        this.codigo = dto.codigo();
        this.descricao = dto.descricao();
        this.planoConta = planoConta;
        this.descricaoSemantica = dto.descricaoSemantica();
    }

}
