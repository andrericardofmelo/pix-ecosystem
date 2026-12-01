# PIX Ecosystem (simulador)

Monorepo Java 25 + Spring Boot 3.5 com APIs por dominio (DICT, SPI/ICOM, orquestracao, canais), simulador Bacen, MongoDB, Kafka e Guava.

## Build

```bash
# Maven em .tools na raiz de Projetos (ou mvn no PATH)
C:\Users\ARSMPRO\cursor\Projetos\.tools\apache-maven-3.9.6\bin\mvn.cmd -f pix-ecosystem/pom.xml clean verify -DskipTests
```

## Qualidade (Sonar)

Analise e cobertura JaCoCo: [docs/sonar.md](docs/sonar.md). CI em `.github/workflows/sonar.yml` (requer secret `SONAR_TOKEN` no GitHub).

## Infra local

```bash
docker compose -f pix-ecosystem/deploy/docker-compose.yml up -d
```

## Portas padrao

| Servico | Porta |
|---------|-------|
| pix-gateway | 8080 |
| pix-orchestrator | 8081 |
| pix-dict-service | 8082 |
| pix-spi-service | 8083 |
| pix-qrcode-service | 8084 |
| pix-med-service | 8085 |
| pix-ledger-mock | 8086 |
| pix-openfinance-adapter | 8087 |
| pix-workers | 8088 |
| mock-icom | 16422 |
| mock-dict | 8443 |

Documentacao:

- [docs/PLAN-ecossistema-pix.md](docs/PLAN-ecossistema-pix.md) (plano e diagrama de arquitetura)
- [docs/ADR-001-architecture.md](docs/ADR-001-architecture.md)
- [docs/ADR-002-virtual-threads.md](docs/ADR-002-virtual-threads.md)