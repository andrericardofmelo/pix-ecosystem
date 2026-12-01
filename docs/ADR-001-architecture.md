# ADR-001: Arquitetura do ecossistema PIX (simulador)

## Status

Aceito.

## Contexto

PSP simulado com mesma topologia de producao: canais -> gateway -> orquestrador -> dominios (DICT, SPI, QR, MED) -> mock Bacen (ICOM + DICT), com MongoDB, Kafka e observabilidade.

## Decisao

- Monorepo Maven multi-modulo, hexagonal por servico.
- Contratos Bacen isolados em `pix-mock-bacen`; adaptadores `BacenIcomClient` / `BacenDictClient` permitem troca mock/RSFN por configuracao.
- Idempotencia HTTP no gateway; `EndToEndId` unico no SPI.
- Outbox transacional em Mongo + publicacao Kafka.

## Consequencias

- Homologacao interna sem RSFN; migracao futura exige certificados ICP-Brasil e conectividade homologada.

## Referencias Bacen

- Manual das Interfaces de Comunicacao (ICOM)
- API DICT e Manual Operacional DICT
- Catálogo de Mensagens SPI (ISO 20022)