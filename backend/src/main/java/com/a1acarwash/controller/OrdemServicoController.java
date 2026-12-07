package com.a1acarwash.controller;

import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.dto.AtualizarStatusRequest;
import com.a1acarwash.dto.OrdemServicoRequest;
import com.a1acarwash.dto.OrdemServicoResponse;
import com.a1acarwash.service.OrdemServicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ordens-servico")
@PreAuthorize("hasAnyRole('GERENTE','ATENDENTE_LAVADOR')")
public class OrdemServicoController {

    private final OrdemServicoService ordemServicoService;

    public OrdemServicoController(OrdemServicoService ordemServicoService) {
        this.ordemServicoService = ordemServicoService;
    }

    @PostMapping
    public ResponseEntity<OrdemServicoResponse> registrar(
            @Valid @RequestBody OrdemServicoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ordemServicoService.registrar(request));
    }

    @GetMapping("/{id}")
    public OrdemServicoResponse buscar(@PathVariable Long id) {
        return ordemServicoService.buscarResponse(id);
    }

    @GetMapping("/status/{status}")
    public List<OrdemServicoResponse> consultarPorStatus(@PathVariable StatusOS status) {
        return ordemServicoService.consultarPorStatus(status);
    }

    @GetMapping("/placa")
    public List<OrdemServicoResponse> consultarPorPlaca(@RequestParam String placa) {
        return ordemServicoService.consultarPorPlaca(placa);
    }

    @GetMapping("/cpf")
    public List<OrdemServicoResponse> consultarPorCpf(@RequestParam String cpf) {
        return ordemServicoService.consultarPorCpf(cpf);
    }

    @PatchMapping("/{id}/status")
    public OrdemServicoResponse atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusRequest request
    ) {
        return ordemServicoService.atualizarStatus(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        ordemServicoService.cancelar(id);
        return ResponseEntity.noContent().build();
    }
}
