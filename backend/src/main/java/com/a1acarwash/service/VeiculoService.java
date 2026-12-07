package com.a1acarwash.service;

import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.Veiculo;
import com.a1acarwash.dto.VeiculoRequest;
import com.a1acarwash.dto.VeiculoResponse;
import com.a1acarwash.dto.MeuVeiculoRequest;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.VeiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.a1acarwash.config.DocumentoValidator;

import java.util.List;

@Service
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final ClienteRepository clienteRepository;
    private final DocumentoValidator documentoValidator;

    public VeiculoService(
            VeiculoRepository veiculoRepository,
            ClienteRepository clienteRepository,
            DocumentoValidator documentoValidator
    ) {
        this.veiculoRepository = veiculoRepository;
        this.clienteRepository = clienteRepository;
        this.documentoValidator = documentoValidator;
    }

    @Transactional
    public VeiculoResponse cadastrar(VeiculoRequest request) {
        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente nao encontrado."
                ));
        String placa = request.placa().trim().toUpperCase();
        try {
            documentoValidator.validarPlaca(placa);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
        if (veiculoRepository.findByPlacaIgnoreCase(placa).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Placa ja cadastrada."
            );
        }

        Veiculo veiculo = new Veiculo();
        veiculo.setPlaca(placa);
        veiculo.setModelo(request.modelo());
        veiculo.setCor(request.cor());
        veiculo.setCliente(cliente);
        veiculo.cadastrar();
        veiculo = veiculoRepository.save(veiculo);
        return map(veiculo);
    }

    @Transactional
    public VeiculoResponse cadastrarParaCliente(MeuVeiculoRequest request, Long clienteId) {
        return cadastrar(new VeiculoRequest(
                request.placa(),
                request.modelo(),
                request.cor(),
                clienteId
        ));
    }

    @Transactional(readOnly = true)
    public VeiculoResponse buscarPorPlaca(String placa) {
        return map(veiculoRepository.findByPlacaIgnoreCase(placa.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Veiculo nao encontrado."
                )));
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listarPorCliente(Long clienteId) {
        return veiculoRepository.findByClienteId(clienteId).stream()
                .map(this::map)
                .toList();
    }

    private VeiculoResponse map(Veiculo veiculo) {
        return new VeiculoResponse(
                veiculo.getId(),
                veiculo.getPlaca(),
                veiculo.getModelo(),
                veiculo.getCor(),
                veiculo.getCliente().getId()
        );
    }
}
