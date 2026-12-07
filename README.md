# A1A Car Wash

Sistema web academico de gestao de lava-rapido, desenvolvido para a disciplina de Analise e Projetos Orientado a Objetos do IFTM Campus Paracatu.

## Confirmacao da stack

1. **Backend:** Java 21 + Spring Boot 3, com Web, Data JPA, Validation e Security; vantagem: tipagem forte e ecossistema maduro; desvantagem: maior configuracao inicial.
2. **Persistencia:** PostgreSQL + Flyway; vantagem: banco robusto e migrations versionadas; desvantagem: infraestrutura local mais pesada que um banco em memoria.
3. **Seguranca e API:** JWT, BCrypt, perfis de acesso e SpringDoc OpenAPI; vantagem: autenticacao stateless e contratos documentados; desvantagem: exige cuidar expiracao, revogacao e separacao de papeis.
4. **Frontend:** React + TypeScript + Vite + Tailwind CSS; vantagem: responsividade, tipagem no cliente e ecossistema amplo; desvantagem: exige coordenacao do contrato com a API.
5. **Infra e testes:** Docker Compose, JUnit 5, Mockito e Testcontainers/H2; vantagem: ambiente reproduzivel e testes em camadas; desvantagem: containers e integrações elevam o custo da execucao local.

**Alternativa considerada:** Node.js + NestJS com TypeScript seria mais homogeneo no frontend/backend e rapido para MVP, mas perde parte da compatibilidade academica com Java/Spring e da maturidade de ferramentas JPA/migrations adotadas aqui.

## Estrutura inicial

```text
apoo/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/a1acarwash/
│       │   │   ├── controller/
│       │   │   ├── service/
│       │   │   ├── repository/
│       │   │   ├── domain/
│       │   │   ├── dto/
│       │   │   └── config/
│       │   └── resources/
│       │       ├── application.yml
│       │       └── db/migration/
│       └── test/java/com/a1acarwash/
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── types/
│   │   └── routes/
│   └── package.json
├── docs/
├── docker-compose.yml
└── README.md
```

## Arquitetura em camadas

- **controller:** recebe HTTP, valida DTOs e documenta os endpoints.
- **service:** implementa regras de negocio e orquestra transacoes.
- **repository:** acessa dados por Spring Data JPA.
- **domain:** representa entidades, enums e metodos de negocio do diagrama.
- **dto:** isola o modelo de API das entidades JPA.
- **config:** configura seguranca, OpenAPI, banco e componentes do sistema.

Os padroes previstos sao Service, Repository, Strategy para formas de pagamento/politicas, Factory para criacao de comprovantes/recibos e Gateway para a operadora de cartao.

## Decisoes do modelo

- **JPA JOINED:** sera usada heranca entre Pessoa/Funcionario e suas especializacoes. Ela evita campos nulos em uma tabela unica e preserva a semantica das classes, mas gera joins nas consultas. TABLE_PER_CLASS ficaria fragmentada e SINGLE_TABLE adicionaria varias colunas nulas.
- Os nomes de classes, atributos e metodos do diagrama serao mantidos com a nomenclatura Java correspondente.
- O gateway real nao sera usado na fase inicial: `OperadoraCartaoGateway` tera uma implementacao mock aprova/recusa por regra simples.
- Dados sensiveis de pagamento nao serao armazenados em texto puro; apenas metadados necessarios serao persistidos, com dados criptograficos protegidos por AES-256.

## Ambiguidades a validar

1. **Agendamento:** relaciona-se opcionalmente a uma OrdemServico, mas o diagrama nao mostra explicitamente atributos de cliente, veiculo ou lavador. A implementacao sera definida em conjunto com o UC08 sem duplicar dados desnecessarios.
2. **Gerente 1:0..* LavadorAtendente:** essa associacao pode representar cadastro gerencial. Como lavadores podem existir sem gerente registrado, sera modelada como relacao opcional no banco.
3. **Pagamento confirmado:** sera considerado o status APROVADO; AUTORIZADO sera um estado intermediario usado principalmente por cartoes.
4. **Desconto:** sera necessario um endpoint ou contexto autenticado de Gerente; o preco/desconto nao podera ser definido pelo atendente.

## Fases

1. Setup, Docker, banco, migrations e entidades.
2. JWT, perfis e gestao basica de funcionarios.
3. Clientes, veiculos e tipos de servico.
4. OS, agendamento e transicoes de status.
5. Pagamento, gateway mock e comprovante.
6. Relatorios e historico.
7. Frontend por perfil.
8. Testes, LGPD/AES-256, Swagger e deploy local.

O desenvolvimento sera entregue em fases. Nesta etapa foi definida apenas a arquitetura da Fase 0.

## Executar localmente

Com Java 21, Maven e Docker Desktop instalados:

```powershell
docker compose up --build
```

O ambiente completo usa PostgreSQL 16, backend Spring Boot e frontend Nginx.

## Credenciais de teste

- Gerente: `gerente@a1acarwash.com.br` / `admin123`
- Cliente Marcos: `marcos@a1acarwash.com.br` / `senha123`
- Lavador João: `joao@a1acarwash.com.br` / `senha123`
- Lavador Carlos: `carlos@a1acarwash.com.br` / `senha123`
- Atendimento Mariana: `mariana@a1acarwash.com.br` / `senha123`

Todas as outras pessoas inseridas pelo seed usam `senha123`.

URLs locais:

- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- PostgreSQL: `localhost:5432`, banco `a1a_car_wash`, usuario/senha `a1a/a1a`

Novo cliente pode criar a conta em `http://localhost:5173/registrar` ou via
`POST http://localhost:8080/auth/registro-cliente`. O cadastro exige CPF preenchido,
senha com pelo menos 8 caracteres, confirmação da senha e consentimento LGPD.
Após o cadastro, a API devolve o mesmo formato do login (JWT, perfil e nome) e a
tela abre a área autenticada do cliente. Há limite local de 5 tentativas por IP
a cada minuto.

### Clientes cadastrados

A tela `/clientes` lista os clientes com paginação de 10 registros e mantém o
formulário para novos cadastros. A equipe pode consultar a lista pelo endpoint
`GET /clientes?page=0&size=10&sort=nome,asc`; o CPF é retornado mascarado.

### Agendamento de lavagem pelo cliente

Na área `/cliente`, o cliente escolhe um veículo, um ou mais serviços ativos,
uma data disponível no calendário e um horário. Datas passadas, dias fechados
e datas com agendamento ativo ficam desabilitadas; um agendamento cancelado
libera novamente a data. O horário respeita a antecedência mínima de uma hora
e a configuração semanal ou exceção definida pelo gerente. Por padrão, a
migration V11 configura 08:00–18:00 de segunda a sábado e fecha aos domingos.
A solicitação fica `AGENDADO` e ainda não cria uma OS. Um gerente ou atendente
aprova em `/agendamentos`; a aprovação muda o status para `CONFIRMADO` e cria
uma OS `AGUARDANDO`, copiando os preços registrados no pedido.

Endpoints principais:

- `GET /cliente/servicos-ativos`
- `GET /cliente/calendario?mes=AAAA-MM`
- `GET /cliente/horarios-disponiveis?data=AAAA-MM-DD&servicoIds=1&servicoIds=2`
- `POST /cliente/agendamentos` com `veiculoId`, `servicoIds` e `dataHora`
- `GET /agendamentos` (gerente ou atendente)
- `PATCH /agendamentos/{id}/confirmar` (gerente ou atendente; cria a OS)

Na página `/gerente/agenda`, o gerente pode editar os horários de cada dia e
cadastrar/remover feriados (fechamento) ou horários especiais. A API de gestão
fica em `/gerente/agenda/horarios-funcionamento` (GET/PUT) e
`/gerente/agenda/excecoes` (GET/POST; remoção por DELETE
`/gerente/agenda/excecoes/{id}`).

Gerente inicial configuravel:

- E-mail: `gerente@a1acarwash.com.br`
- Senha: `admin123`

Altere os valores com `APP_GERENTE_EMAIL` e `APP_GERENTE_SENHA` antes do primeiro start em ambiente compartilhado.

## Testes

```powershell
cd backend
mvn test
```

Os testes unitarios cobrem calculo de OS, cancelamento e gateway mock. Testcontainers/H2 ficam disponiveis para testes de integracao nas evolucoes posteriores.
