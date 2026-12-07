package com.a1acarwash.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false)
    private FormaPagamento formaPagamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamento status = StatusPagamento.PENDENTE;

    @Column(name = "data_pagamento")
    private LocalDateTime dataPagamento;

    @Column(name = "dados_pagamento_criptografados", length = 2048)
    private String dadosPagamentoCriptografados;

    public void processar() {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor de pagamento invalido.");
        }
        if (status == StatusPagamento.APROVADO) {
            throw new IllegalStateException("Pagamento ja confirmado.");
        }
    }

    public String gerarRecibo() {
        if (status != StatusPagamento.APROVADO) {
            throw new IllegalStateException("Somente pagamento aprovado gera comprovante.");
        }
        return "Comprovante A1A - pagamento #" + id + " - R$ " + valor;
    }
}
