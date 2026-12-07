package com.a1acarwash.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "lavador_atendente")
@PrimaryKeyJoinColumn(name = "id")
public class LavadorAtendente extends Funcionario {

    @Column(nullable = false)
    private String especialidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusFuncionario status = StatusFuncionario.DISPONIVEL;

    @ManyToOne(fetch = FetchType.LAZY)
    private Gerente gerente;

    @Override
    public BigDecimal calcularComissao() {
        return BigDecimal.ZERO;
    }

    public void atualizarStatusOS(OrdemServico os) {
        if (os == null) {
            throw new IllegalArgumentException("Ordem de servico obrigatoria.");
        }
    }

    public void executarServico(OrdemServico os) {
        if (status != StatusFuncionario.DISPONIVEL) {
            throw new IllegalStateException("Lavador nao esta disponivel.");
        }
        atualizarStatusOS(os);
    }
}
