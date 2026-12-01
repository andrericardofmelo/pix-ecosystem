# SLOs (simulador)

| Indicador | Meta |
|-----------|------|
| Liquidação CPM P95 | < 3s (interno) |
| Liquidação CPM P99 | < 10s |
| Idempotency replay sem duplo débito | 100% |
| EndToEndId duplicado em SPI outbound | 0 |
| Disponibilidade mock Bacen (homologacao) | 99.5% |

Alertas sugeridos (AMP/Grafana):

- `icom_message_outbound_errors_total` > 10/min
- `pix_payment_settled_latency` P95 > 3s
- DLQ `pix.payment.events.dlq` rate > 0