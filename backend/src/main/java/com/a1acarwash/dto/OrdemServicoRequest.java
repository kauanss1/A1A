package com.a1acarwash.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public record OrdemServicoRequest(
        @NotNull Long clienteId,
        @NotNull Long veiculoId,
        Long lavadorAtendenteId,
        LocalDateTime dataHoraAgendamento,
        @Size(min = 1) @Valid List<ItemServicoRequest> itens
) {
}
