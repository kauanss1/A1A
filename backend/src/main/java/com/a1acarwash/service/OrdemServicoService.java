package com.a1acarwash.service;

import com.a1acarwash.domain.Agendamento;
import com.a1acarwash.domain.Cliente;
import com.a1acarwash.domain.ItemServico;
import com.a1acarwash.domain.LavadorAtendente;
import com.a1acarwash.domain.OrdemServico;
import com.a1acarwash.domain.StatusAgendamento;
import com.a1acarwash.domain.StatusFuncionario;
import com.a1acarwash.domain.StatusOS;
import com.a1acarwash.domain.TipoServico;
import com.a1acarwash.domain.Veiculo;
import com.a1acarwash.dto.AtualizarStatusRequest;
import com.a1acarwash.dto.OrdemServicoRequest;
import com.a1acarwash.dto.OrdemServicoResponse;
import com.a1acarwash.repository.AgendamentoRepository;
import com.a1acarwash.repository.ClienteRepository;
import com.a1acarwash.repository.LavadorAtendenteRepository;
import com.a1acarwash.repository.OrdemServicoRepository;
import com.a1acarwash.repository.TipoServicoRepository;
import com.a1acarwash.repository.VeiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrdemServicoService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final ClienteRepository clienteRepository;
    private final VeiculoRepository veiculoRepository;
    private final LavadorAtendenteRepository lavadorRepository;
    private final TipoServicoRepository tipoServicoRepository;
    private final AgendamentoRepository agendamentoRepository;

    public OrdemServicoService(
            OrdemServicoRepository ordemServicoRepository,
            ClienteRepository clienteRepository,
            VeiculoRepository veiculoRepository,
            LavadorAtendenteRepository lavadorRepository,
            TipoServicoRepository tipoServicoRepository,
            AgendamentoRepository agendamentoRepository
    ) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.clienteRepository = clienteRepository;
        this.veiculoRepository = veiculoRepository;
        this.lavadorRepository = lavadorRepository;
        this.tipoServicoRepository = tipoServicoRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    @Transactional
    public OrdemServicoResponse registrar(OrdemServicoRequest request) {
        if (request.itens() == null || request.itens().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OS exige pelo menos 1 servico."
            );
        }

        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente nao encontrado."
                ));
        Veiculo veiculo = veiculoRepository.findById(request.veiculoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Veiculo nao encontrado."
                ));
        if (!veiculo.getCliente().getId().equals(cliente.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Veiculo nao pertence ao cliente."
            );
        }

        OrdemServico os = new OrdemServico();
        os.setCliente(cliente);
        os.setVeiculo(veiculo);
        os.setDataHora(LocalDateTime.now());
        os.setStatus(StatusOS.AGUARDANDO);

        for (var itemRequest : request.itens()) {
            TipoServico tipoServico = tipoServicoRepository.findById(itemRequest.tipoServicoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Tipo de servico nao encontrado."
                    ));
            ItemServico item = new ItemServico();
            item.setTipoServico(tipoServico);
            item.setQuantidade(itemRequest.quantidade());
            item.setPrecoUnitario(tipoServico.getPrecoBase());
            os.addItemServico(item);
        }
        os.calcularValorTotal();

        if (request.dataHoraAgendamento() != null) {
            if (request.dataHoraAgendamento()
                    .isBefore(LocalDateTime.now().plusHours(1))) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Agendamento exige ao menos 1 hora de antecedencia."
                );
            }
            Agendamento agendamento = new Agendamento();
            agendamento.setDataHora(request.dataHoraAgendamento());
            agendamento.setStatus(StatusAgendamento.AGENDADO);
            agendamentoRepository.save(agendamento);
            os.setAgendamento(agendamento);
        }

        LavadorAtendente lavador = null;
        if (request.lavadorAtendenteId() != null) {
            lavador = lavadorRepository.findById(request.lavadorAtendenteId())
                    .orElse(null);
        }
        if (lavador != null
                && lavador.isAtivo()
                && lavador.getStatus() == StatusFuncionario.DISPONIVEL) {
            os.setLavadorAtendente(lavador);
            lavador.setStatus(StatusFuncionario.OCUPADO);
            if (os.getAgendamento() != null) {
                os.getAgendamento().setLavadorAtendente(lavador);
            }
        } else {
            os.setLavadorAtendente(null);
        }

        os = ordemServicoRepository.save(os);
        return map(os);
    }

    @Transactional
    public OrdemServicoResponse atualizarStatus(
            Long id,
            AtualizarStatusRequest request
    ) {
        OrdemServico os = buscar(id);

        // Atribuir lavador se informado e OS ainda nao tiver um
        if (request.lavadorAtendenteId() != null && os.getLavadorAtendente() == null) {
            LavadorAtendente lavador = lavadorRepository.findById(request.lavadorAtendenteId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Lavador nao encontrado."));
            if (!lavador.isAtivo() || lavador.getStatus() != StatusFuncionario.DISPONIVEL) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Lavador nao esta disponivel.");
            }
            os.setLavadorAtendente(lavador);
            lavador.setStatus(StatusFuncionario.OCUPADO);
        }

        if (request.status() == StatusOS.CANCELADO) {
            os.cancelar();
        } else {
            validarTransicao(os.getStatus(), request.status());
            if (request.status() == StatusOS.EM_LAVAGEM
                    && os.getLavadorAtendente() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "OS sem lavador nao pode iniciar. Atribua um lavador antes."
                );
            }
            if (request.status() == StatusOS.FINALIZADO
                    && os.getStatus() != StatusOS.PRONTO) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Somente OS PRONTO pode seguir para finalizacao."
                );
            }
            os.atualizarStatus(request.status());
        }
        return map(ordemServicoRepository.save(os));
    }

    @Transactional
    public void cancelar(Long id) {
        OrdemServico os = buscar(id);
        if (os.getAgendamento() != null
                && os.getAgendamento().getDataHora()
                .isBefore(LocalDateTime.now().plusHours(1))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cancelamento exige ao menos 1 hora de antecedencia."
            );
        }
        os.cancelar();
        if (os.getLavadorAtendente() != null) {
            os.getLavadorAtendente().setStatus(StatusFuncionario.DISPONIVEL);
        }
        if (os.getAgendamento() != null) {
            os.getAgendamento().cancelar();
        }
        atribuirPrimeiraOSDaFila(os.getLavadorAtendente());
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponse buscarResponse(Long id) {
        return map(buscar(id));
    }

    @Transactional(readOnly = true)
    public Long buscarClienteId(Long id) {
        return buscar(id).getCliente().getId();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> consultarPorCliente(Long clienteId) {
        return ordemServicoRepository.findByClienteId(clienteId).stream()
                .map(this::map)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> consultarPorStatus(StatusOS status) {
        return ordemServicoRepository.findByStatus(status).stream().map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> consultarPorPlaca(String placa) {
        return ordemServicoRepository.findByVeiculoPlacaContainingIgnoreCase(placa)
                .stream().map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> consultarPorCpf(String cpf) {
        return ordemServicoRepository.findByClienteCpf(cpf)
                .stream().map(this::map).toList();
    }

    private OrdemServico buscar(Long id) {
        return ordemServicoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ordem de servico nao encontrada."
                ));
    }

    private void validarTransicao(StatusOS atual, StatusOS novo) {
        if (atual == StatusOS.FINALIZADO || atual == StatusOS.CANCELADO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OS finalizada ou cancelada nao pode ser alterada."
            );
        }
        boolean valida = switch (atual) {
            case AGUARDANDO -> novo == StatusOS.EM_LAVAGEM || novo == StatusOS.CANCELADO;
            case EM_LAVAGEM -> novo == StatusOS.PRONTO;
            case PRONTO -> novo == StatusOS.FINALIZADO;
            default -> false;
        };
        if (!valida) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transicao invalida de " + atual + " para " + novo + "."
            );
        }
    }

    private void atribuirPrimeiraOSDaFila(LavadorAtendente lavadorLiberado) {
        if (lavadorLiberado == null
                || lavadorLiberado.getStatus() != StatusFuncionario.DISPONIVEL) {
            return;
        }
        ordemServicoRepository
                .findFirstByStatusAndLavadorAtendenteIsNullOrderByDataHoraAsc(StatusOS.AGUARDANDO)
                .ifPresent(osFila -> {
                    osFila.setLavadorAtendente(lavadorLiberado);
                    lavadorLiberado.setStatus(StatusFuncionario.OCUPADO);
                    ordemServicoRepository.save(osFila);
                });
    }

    private OrdemServicoResponse map(OrdemServico os) {
        int duracao = os.getItensServico().stream()
                .mapToInt(item -> item.getTipoServico().getDuracaoMin()
                        * item.getQuantidade())
                .sum();
        return new OrdemServicoResponse(
                os.getId(),
                os.getDataHora(),
                os.getStatus(),
                os.getValorTotal(),
                duracao,
                os.getCliente().getId(),
                os.getVeiculo().getId(),
                os.getLavadorAtendente() == null
                        ? null
                        : os.getLavadorAtendente().getId()
        );
    }
}
