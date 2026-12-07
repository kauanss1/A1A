# Rastreabilidade RF -> UC -> dominio -> endpoint

| Requisito | Caso de uso | Classes/servicos | Endpoint principal |
|---|---|---|---|
| RF01 | UC02 | Cliente, Veiculo, ClienteService, VeiculoService | POST /clientes; POST /veiculos |
| RF02 | UC03 | OrdemServico, ItemServico, OrdemServicoService | POST /ordens-servico |
| RF03 | UC04, UC05 | OrdemServico.atualizarStatus, OrdemServicoService | GET /ordens-servico/{id}; PATCH /ordens-servico/{id}/status |
| RF04 | UC06 | Pagamento, OperadoraCartaoGateway, PagamentoService | POST /pagamentos/ordens/{ordemServicoId} |
| RF05 | UC08 | Gerente, LavadorAtendente, FuncionarioService | /funcionarios |
| RF06 | UC01 | Pessoa, AuthService, JwtService | POST /auth/login |
| RF07 | UC09 | TipoServico, TipoServicoService | /tipos-servico |
| RF08 | UC12 | Cliente, Agendamento, AgendamentoService, OrdemServicoService, AgendaConfiguracaoService | POST/GET /cliente/agendamentos; GET /cliente/calendario; GET /cliente/horarios-disponiveis; /gerente/agenda/*; GET /agendamentos; PATCH /agendamentos/{id}/confirmar |
| RF09 | UC07 | OrdemServico.cancelar, OrdemServicoService | DELETE /ordens-servico/{id} |
| RF10 | UC06 | Pagamento.gerarRecibo, PagamentoService | GET /pagamentos/{id}/comprovante.pdf |
| RF11 | UC10 | RelatorioHistoricoService | /relatorios/* |
| RF12 | UC11 | Cliente.consultarHistorico, RelatorioHistoricoService | /historico/* |

No agendamento de lavagem, o cliente envia uma solicitacao pendente com veiculo,
servicos e horario. Um gerente ou atendente aprova a solicitacao; a aprovacao
gera uma OrdemServico em status AGUARDANDO com os precos registrados no pedido.
O calendario respeita os horarios semanais e excecoes gerenciadas pelo gerente.
Cada agendamento nao cancelado reserva o dia inteiro; cancelamentos liberam a data.
