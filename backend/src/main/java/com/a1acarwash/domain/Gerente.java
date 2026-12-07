package com.a1acarwash.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "gerente")
@PrimaryKeyJoinColumn(name = "id")
public class Gerente extends Funcionario {

    @Column(nullable = false, unique = true)
    private String matricula;

    @Override
    public BigDecimal calcularComissao() {
        return getSalario();
    }

    public LavadorAtendente cadastrarFuncionario() {
        throw new UnsupportedOperationException("Disponivel na fase de gestao de funcionarios.");
    }

    public LavadorAtendente editarFuncionario(LavadorAtendente lavadorAtendente) {
        throw new UnsupportedOperationException("Disponivel na fase de gestao de funcionarios.");
    }

    public void desativarFuncionario(LavadorAtendente lavadorAtendente) {
        throw new UnsupportedOperationException("Disponivel na fase de gestao de funcionarios.");
    }

    public Object gerarRelatorios() {
        throw new UnsupportedOperationException("Disponivel na fase de relatorios.");
    }
}
