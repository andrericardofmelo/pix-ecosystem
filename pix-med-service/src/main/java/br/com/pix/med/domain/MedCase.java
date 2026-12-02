package br.com.pix.med.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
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
}