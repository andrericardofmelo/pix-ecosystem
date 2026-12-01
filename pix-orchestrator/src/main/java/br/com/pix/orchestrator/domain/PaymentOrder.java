package br.com.pix.orchestrator.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEndToEndId() {
        return endToEndId;
    }

    public void setEndToEndId(String endToEndId) {
        this.endToEndId = endToEndId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getPayerAccount() {
        return payerAccount;
    }

    public void setPayerAccount(String payerAccount) {
        this.payerAccount = payerAccount;
    }

    public String getPayerIspb() {
        return payerIspb;
    }

    public void setPayerIspb(String payerIspb) {
        this.payerIspb = payerIspb;
    }

    public String getPayeeKey() {
        return payeeKey;
    }

    public void setPayeeKey(String payeeKey) {
        this.payeeKey = payeeKey;
    }

    public String getPayeeIspb() {
        return payeeIspb;
    }

    public void setPayeeIspb(String payeeIspb) {
        this.payeeIspb = payeeIspb;
    }

    public String getPayeeAccount() {
        return payeeAccount;
    }

    public void setPayeeAccount(String payeeAccount) {
        this.payeeAccount = payeeAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}