# ADR-002: Virtual threads em APIs de alta volumetria

## Status

Aceito.

## Contexto

Pagamentos Pix exigem APIs com alto throughput e muitas chamadas bloqueantes (HTTP para DICT/SPI/ledger, MongoDB, cache Guava).

## Decisao

Habilitar `spring.threads.virtual.enabled=true` (Project Loom) nos servicos Tomcat de maior carga:

- `pix-gateway`, `pix-openfinance-adapter` (canais)
- `pix-orchestrator` (saga)
- `pix-dict-service`, `pix-spi-service`, `pix-qrcode-service`
- `pix-ledger-mock`, `mock-icom`, `mock-dict`

Servicos fora do hot path (`pix-med-service`, `pix-workers`) permanecem com threads de plataforma no consumo Kafka.

## Consequencias

- Maior concorrencia com menor custo de thread em I/O bloqueante; pinning ainda possivel com JNI/synchronized nativo — evitar em caminhos quentes.
- Requer Java 21+ (projeto em Java 25).