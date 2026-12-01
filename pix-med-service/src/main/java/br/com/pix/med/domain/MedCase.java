package br.com.pix.med.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document("med_cases")
public class MedCase {

    @Id
    private String id;
    private String rootEndToEndId;
    private BigDecimal requestedAmount;
    private BigDecimal refundedAmount;
    private MedStatus status;
    private String analysisResult;
    private Instant openedAt;
    private Instant closedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRootEndToEndId() {
        return rootEndToEndId;
    }

    public void setRootEndToEndId(String rootEndToEndId) {
        this.rootEndToEndId = rootEndToEndId;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public void setRequestedAmount(BigDecimal requestedAmount) {
        this.requestedAmount = requestedAmount;
    }

    public BigDecimal getRefundedAmount() {
        return refundedAmount;
    }

    public void setRefundedAmount(BigDecimal refundedAmount) {
        this.refundedAmount = refundedAmount;
    }

    public MedStatus getStatus() {
        return status;
    }

    public void setStatus(MedStatus status) {
        this.status = status;
    }

    public String getAnalysisResult() {
        return analysisResult;
    }

    public void setAnalysisResult(String analysisResult) {
        this.analysisResult = analysisResult;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(Instant openedAt) {
        this.openedAt = openedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }
}