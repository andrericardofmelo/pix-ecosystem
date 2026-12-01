---
name: Ecossistema PIX Simulator
overview: Greenfield de um ecossistema PIX completo em Java/Spring, com canais (Mobile, IB, Open Finance), orquestração interna, adaptadores ICOM/SPI e DICT, simulador Bacen contratualmente alinhado aos manuais, MongoDB + Guava + Kafka, e mapeamento AWS para produção futura com observabilidade e idempotência de ponta a ponta.
todos:
  - id: scaffold-monorepo
    content: Criar pix-ecosystem (parent Maven, módulos vazios, docker-compose Mongo/Kafka, ADR-001 arquitetura)
    status: completed
  - id: cross-cutting
    content: Implementar pix-common (ISO20022 core), pix-security (mTLS), pix-observability (OTel/Micrometer)
    status: completed
  - id: mock-bacen
    content: Entregar mock-icom + mock-dict com contratos ICOM/DICT e cenários de falha
    status: completed
  - id: dict-domain
    content: "pix-dict-service: chaves, claims, cache Guava, Mongo, integração mock-dict"
    status: completed
  - id: spi-domain
    content: "pix-spi-service: cliente ICOM CPM/CSM, inbox/outbound, correlação pacs.*"
    status: completed
  - id: orchestration
    content: "pix-orchestrator + pix-ledger-mock: sagas pagamento, idempotência, outbox Kafka"
    status: completed
  - id: channels
    content: pix-gateway (Mobile/IB) e pix-openfinance-adapter
    status: completed
  - id: qr-csm-med
    content: pix-qrcode-service, fluxos CSM, pix-med-service (devoluções + MED)
    status: completed
  - id: workers-infra
    content: pix-workers (consumidores/DLQ) + deploy/aws esboço Terraform e SLOs
    status: completed
isProject: false
---

# Plano: Ecossistema PIX (simulador + arquitetura de produção)

## Contexto e premissas

- **Papel**: simulador/homologação interna com **mesma topologia** de um PSP (adaptadores, certificados, canais CPM/CSM), trocando endpoints reais por [`pix-mock-bacen`](pix-mock-bacen) até homologação RSFN.
- **Escopo funcional**: arranjo completo (DICT, SPI/ICOM, iniciação/QR, canal secundário, devoluções, MED, portabilidade/reivindicação, Open Finance como canal).
- **Stack fixa**: Java 25, Spring Boot 3.5.x, **MongoDB**, **Guava Cache**, **Apache Kafka**, métricas **Micrometer** + **OpenTelemetry**.
- **Referências Bacen** (fonte de verdade por domínio):
  - Conectividade/API: [Manual das Interfaces de Comunicação](https://bcb.gov.br/content/estabilidadefinanceira/cedsfn/Manual%20das%20Interfaces%20de%20Comunica%C3%A7%C3%A3o-1.12.pdf)
  - DICT: [API DICT](https://bcb.gov.br/content/estabilidadefinanceira/pix/API-DICT.html), [Manual Operacional DICT](https://bcb.gov.br/content/estabilidadefinanceira/pix/Regulamento_Pix/X_ManualOperacionaldoDICT.pdf)
  - Mensagens SPI: Catálogo SFN Vol. VI + Anexo Catálogo de Mensagens SPI
  - Iniciação/QR: [Manual de Padrões para Iniciação do Pix](https://www.bcb.gov.br/content/estabilidadefinanceira/pix/Regulamento_Pix/II_ManualdePadroesparaIniciacaodoPix.pdf)
  - CSM: [Guia Canal Secundário](https://www.bcb.gov.br/content/estabilidadefinanceira/pix/Guia_Implementacao_Canal_Secundario_Transmissao_Mensagens.pdf)
  - MED: [Guia MED](https://bcb.gov.br/content/estabilidadefinanceira/pix/Guia_MED.pdf)
  - Segurança: Manual de Segurança do SFN + TLS mútuo ICP-Brasil (mesmo contrato no simulador)

## Arquitetura lógica

```mermaid
flowchart TB
  subgraph channels [Canais]
    Mobile[Mobile BFF]
    IB[Internet Banking BFF]
    OF[OpenFinance Adapter]
  end

  subgraph edge [Edge]
    GW[pix-gateway]
    Auth[pix-security]
  end

  subgraph core [Core de negócio]
    Orch[pix-orchestrator]
    DictSvc[pix-dict-service]
    SpiSvc[pix-spi-service]
    QRSvc[pix-qrcode-service]
    MedSvc[pix-med-service]
    Ledger[pix-ledger-mock]
  end

  subgraph async [Eventos]
    Kafka[(Kafka)]
    Workers[pix-workers]
  end

  subgraph data [Dados]
    Mongo[(MongoDB)]
    Guava[Guava Cache]
  end

  subgraph bacen [Simulador Bacen]
    MockICOM[mock-icom SPI]
    MockDICT[mock-dict]
  end

  Mobile --> GW
  IB --> GW
  OF --> GW
  GW --> Auth
  GW --> Orch
  Orch --> DictSvc
  Orch --> SpiSvc
  Orch --> QRSvc
  Orch --> MedSvc
  Orch --> Ledger
  DictSvc --> Guava
  DictSvc --> MockDICT
  SpiSvc --> MockICOM
  Orch --> Mongo
  DictSvc --> Mongo
  SpiSvc --> Mongo
  Orch --> Kafka
  Kafka --> Workers
  Workers --> SpiSvc
  Workers --> DictSvc
```

### Padrões transversais (antes de codar domínios)

| Tema | Decisão |
|------|--------|
| **Monorepo Maven** | Parent BOM + módulos por domínio e `pix-mock-bacen` isolado |
| **Hexagonal** | `domain` / `application` / `infrastructure` em cada serviço |
| **Idempotência HTTP** | Header `Idempotency-Key` no gateway; persistência em Mongo com índice único `(channel, clientId, key)`; resposta cacheada por 24h |
| **Idempotência SPI** | `EndToEndId` único; dedupe inbound/outbound no `pix-spi-service`; correlation id = `BizMsgIdr` / `MsgId` |
| **Outbox + Kafka** | Publicação confiável de eventos de domínio (`PaymentInitiated`, `PaymentSettled`, `RefundRequested`, etc.) |
| **Guava** | Cache de consulta DICT (TTL conforme política interna + invalidação em eventos Kafka); cache de JWKS/certs; rate-limit local complementar |
| **Observabilidade** | OpenTelemetry traces (W3C), Micrometer counters/histograms por domínio, logs JSON com `traceId`, `e2eId`, `ispb` |
| **Segurança** | mTLS cliente SPI/DICT; vault de certificados; assinatura de payloads DICT; segregação de secrets (AWS Secrets Manager no deploy) |

## Estrutura de repositório proposta

Criar em `C:\Users\ARSMPRO\cursor\Projetos\pix-ecosystem\`:

```
pix-ecosystem/
  pom.xml                          # parent + dependencyManagement
  docs/                            # ADRs, mapa manuais Bacen -> módulos
  deploy/
    docker-compose.yml             # local: mongo, kafka, mock-bacen, serviços
    aws/                           # Terraform/CDK (fase infra)
  pix-common/                      # ISO20022 bindings, money, errors, ids
  pix-security/                    # mTLS, keystores, JWT canal interno
  pix-observability/               # OTel config, métricas padrão PIX
  pix-gateway/                     # REST público Mobile/IB
  pix-openfinance-adapter/         # iniciação por OF (FAPI patterns)
  pix-orchestrator/                # sagas / state machines
  pix-dict-service/                # chaves, claims, vínculos, antifraud sync
  pix-spi-service/                 # ICOM client, CPM/CSM, inbox/outbox SPI
  pix-qrcode-service/              # BR Code emv/txid/cobrança
  pix-med-service/                 # MED + devoluções regulatórias
  pix-ledger-mock/                 # contas/saldos/bloqueios para simulador
  pix-workers/                     # consumidores Kafka + retries DLQ
  pix-mock-bacen/
    mock-icom/                     # POST/GET msgs, filas, liquidação simulada
    mock-dict/                     # OpenAPI DICT compatível
```

## Domínios e escopo de implementação

### 1. Fundação (`pix-common`, `pix-security`, `pix-observability`)

- Gerar/organizar bindings **ISO 20022** para mensagens SPI prioritárias: `pacs.008`, `pacs.002`, `pacs.004`, `admi.002`, `pibr.001/002`, `pain.013/014`, `camt.025`, `trck.002`.
- Utilitários: `EndToEndId`, `TxId`, validações CPF/CNPJ/chave, mapeamento erros Bacen → API interna.
- Cliente HTTP com **mTLS**, respeito a **DNS TTL**, pools separados **CPM** (timeouts ~10s) e **CSM** (async).
- Métricas mínimas: `pix_payment_initiated_total`, `pix_payment_settled_latency`, `dict_lookup_cache_hit_ratio`, `icom_message_outbound_errors`, `idempotency_replay_total`.

### 2. `pix-mock-bacen` (contrato primeiro)

Implementar **antes** dos adaptadores reais, para destravar homologação interna:

- **mock-icom**: espelha ICOM (`POST /api/v1/in/{ispb}/msgs`, polling/recebimento outbound), simula liquidação LBTR, gera `pacs.002`, valida canal CPM vs CSM por `tipoPrioridadePagamento` (ex.: `PAGAGD` → CSM).
- **mock-dict**: implementa subset OpenAPI DICT (CRUD chave, consulta, claims/portabilidade, sync antifraud, devoluções MED-related).
- Cenários de teste embutidos: timeout, `admi.002`, rejeição `pacs.002`, indisponibilidade parcial.

### 3. `pix-dict-service`

| Feature | Como |
|--------|------|
| Cadastro/consulta/remoção chaves | Proxy + políticas internas; cache Guava em consulta |
| Reivindicação/portabilidade | State machine + eventos Kafka |
| Vínculo desconhecido / estatísticas | Jobs + persistência Mongo |
| Integração MED/DICT | Consumir eventos `pix-med-service` |

Persistência Mongo: `dict_keys`, `dict_claims`, `dict_audit`.

### 4. `pix-spi-service` (ICOM)

- **Outbound**: montagem XML assinada, batch até 10 msgs, roteamento CPM/CSM.
- **Inbound**: worker recebe msgs do mock/real, dispatch por tipo, atualiza_orchestrator.
- **Regras canal** (Catálogo SFN): `pacs.004` sempre CPM; `pacs.008` PAGAGD → CSM; respostas no mesmo canal da operação.
- Persistência: `spi_messages` (raw + parsed), `spi_correlations`, índices por `MsgId`/`EndToEndId`.

### 5. `pix-orchestrator` (coração do fluxo)

State machines por tipo de operação:

- Pagamento imediato (chave ou QR)
- Recebimento (`pacs.008` inbound)
- Devolução manual (`pacs.004` + `FR01`)
- Pix agendado / cobrança (CSM + `pain.013/014`, `trck.002`)
- MED (orquestra com `pix-med-service` + DICT)
- Saque/Troco / Pix Automático (quando aplicável aos fluxos do manual de iniciação)

Integração com `pix-ledger-mock` para débito/crédito/bloqueio antes do envio SPI.

### 6. `pix-qrcode-service`

- BR Code estático/dinâmico, payload location, `txid`, cobrança com vencimento.
- Validação conforme Manual de Iniciação; API interna usada por Mobile/IB/OF.

### 7. `pix-med-service`

- Abertura/análise/fechamento MED, bloqueio de saldo, prazos (referência Manual de Tempos).
- Devolução `pacs.004` vs `pacs.008` fraudulenta (`IPRT`) conforme Guia MED.

### 8. Canais

- **`pix-gateway`**: APIs Mobile/IB (OAuth2/JWT institucional), rate limit, idempotency.
- **`pix-openfinance-adapter`**: traduz iniciação OF → comandos do orchestrator (sem duplicar regra SPI).

### 9. `pix-workers` + Kafka

**Tópicos sugeridos** (particionados por `ispb` ou `accountId`):

- `pix.payment.commands`, `pix.payment.events`
- `pix.spi.inbound`, `pix.spi.outbound`
- `pix.dict.events`, `pix.med.commands`, `pix.med.events`
- DLQ: `*.dlq` com retry exponencial

Padrão **transactional outbox** em Mongo para consistência com estado da saga.

## Mapa AWS (produção / paridade com simulador)

| Componente | AWS |
|------------|-----|
| APIs Spring | **EKS** (ou ECS Fargate) com HPA por CPU e latência P95 |
| MongoDB | **Amazon DocumentDB** ou **MongoDB Atlas** na VPC |
| Kafka | **Amazon MSK** |
| Cache local Guava | in-pod (stateless); para cache distribuído futuro: ElastiCache opcional |
| Secrets/cert ICP | **Secrets Manager** + init container para keystore |
| Entrada HTTP | **API Gateway** + **WAF**; mTLS na borda para parceiros |
| Observabilidade | **CloudWatch** + **AMP/AMG** (Prometheus/Grafana) ou Datadog; OTel Collector sidecar |
| RSFN futura | **Direct Connect / VPN** para rede homologada (fora do escopo do simulador, mas VPC dedicada `pix-connectivity`) |
| CI/CD | CodePipeline/GitHub Actions → ECR → deploy canário |

`deploy/docker-compose.yml` local espelha: Mongo, Redpanda/MSK local, todos os serviços, mock-bacen.

## Ordem de execução recomendada (mesmo com escopo completo)

Implementar em ondas para manter integração contínua:

1. **Onda 0**: monorepo, common, security, observability, docker-compose, mock-icom pibr + pacs.008/002 loop.
2. **Onda 1**: DICT completo no mock + `pix-dict-service` + consulta com cache.
3. **Onda 2**: pagamento ponta a ponta (Mobile → orchestrator → ledger → SPI → liquidação).
4. **Onda 3**: QR/cobrança + canal secundário.
5. **Onda 4**: devoluções + MED.
6. **Onda 5**: claims/portabilidade + Open Finance + hardening performance/load tests.
7. **Onda 6**: Terraform AWS + pipeline + SLOs/alertas.

## SLOs e testes de aceitação (simulador)

- **CPM**: P95 liquidação interna < 3s (simulador); 99% < 10s (alinhado expectativa usuário).
- **Idempotência**: mesma `Idempotency-Key` → mesma resposta sem duplo débito.
- **SPI**: zero duplicidade de `EndToEndId` em 1M transações sintéticas.
- **Testes**: Testcontainers (Mongo/Kafka); suite de conformidade por mensagem ISO; contrato OpenAPI DICT/ICOM contra mock.

## Riscos e mitigação

- **Complexidade ISO 20022**: centralizar mapeamentos em `pix-common`; validar com exemplos do Catálogo SPI.
- **Arranjo completo de uma vez**: manter feature flags por domínio; mock-bacen evolui em paralelo.
- **Migração mock → Bacen**: interfaces `BacenDictClient` / `BacenIcomClient` com impl `mock` e `rsfn` (só troca config).

## Documentação viva

Criar `docs/domains/` com uma página por domínio: requisitos regulatório, endpoints, eventos Kafka, coleções Mongo, métricas e casos de teste — sempre linkando o PDF/HTML Bacen correspondente.
