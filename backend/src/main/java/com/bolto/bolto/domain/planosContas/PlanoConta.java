package com.bolto.bolto.domain.planosContas;

import java.util.ArrayList;
import java.util.List;

import com.bolto.bolto.domain.subPlanosContas.SubPlanoConta;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = PlanoConta.TABLE_NAME)
@Data
@EqualsAndHashCode(of = "id")
public class PlanoConta {
    public static final String TABLE_NAME = "planoContas";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", unique = true,nullable = false)
    private Long id;

    @Column(name = "codigo", length = 20, nullable = false)
    private String codigo;

    @Column(name = "descricao", length = 255, nullable = false)
    private String descricao;

    @OneToMany(mappedBy = "planoConta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SubPlanoConta> subPlanos = new ArrayList<>();

    public void configurarCadastroPlanoConta(RequestPlanoContaDTO dto){
        this.codigo = dto.codigo();
        this.descricao = dto.descricao();
    }

}
