# ADR-003: APIs com Java moderno e Lombok

## Contexto

O ecossistema usa Java 25 e Spring Boot 3.5. As APIs REST evoluíram para reduzir boilerplate e alinhar com boas práticas atuais.

## Decisões

| Camada | Escolha | Motivo |
|--------|---------|--------|
| DTOs de entrada/saída HTTP | **Records** + `jakarta.validation` | Imutáveis, JSON nativo, sem Lombok Builder |
| Entidades Mongo (`@Document`) | **Lombok `@Getter` / `@Setter`** | Spring Data exige mutabilidade |
| Services/controllers | **`@RequiredArgsConstructor`** | Injeção por construtor sem código repetido |
| Erros de domínio | **`ProblemDetail` (RFC 7807)** | Padrão Spring 6 para respostas HTTP |
| Builder | **Não usar Lombok `@Builder`** | Records cobrem DTOs; entidades usam setters |

## Auto-configuração

`PixWebAutoConfiguration` em `pix-common` registra `PixExceptionHandler` em todas as apps web que dependem do módulo.

## Cobertura JaCoCo

Relatório agregado: `coverage-report/target/site/jacoco-aggregate/index.html`.