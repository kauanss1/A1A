package com.a1acarwash.dto;

import com.a1acarwash.domain.StatusOS;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrdemServicoResponse(
        Long id,
        LocalDateTime dataHora,
        StatusOS status,
        BigDecimal valorTotal,
        Integer duracaoMin,
        Long clienteId,
        Long veiculoId,
        Long lavadorAtendenteId
) {
}
