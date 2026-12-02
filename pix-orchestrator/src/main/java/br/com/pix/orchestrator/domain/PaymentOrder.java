package br.com.pix.orchestrator.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Document("payment_orders")
public class PaymentOrder {

    @Id
    private String id;
    @Indexed(unique = true)
    private String endToEndId;
    private String idempotencyKey;
    private String payerAccount;
    private String payerIspb;
    private String payeeKey;
    private String payeeIspb;
    private String payeeAccount;
    private BigDecimal amount;
    private PaymentStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}