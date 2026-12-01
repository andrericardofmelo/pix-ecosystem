package br.com.pix.med.service;

import br.com.pix.common.events.PixEventTypes;
import br.com.pix.common.ids.EndToEndIdGenerator;
import br.com.pix.common.kafka.PixTopics;
import br.com.pix.med.domain.MedCase;
import br.com.pix.med.domain.MedStatus;
import br.com.pix.med.repo.MedCaseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class MedWorkflowService {

    private final MedCaseRepository repository;
    private final RestClient ledgerClient;
    private final RestClient spiClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public MedWorkflowService(
            MedCaseRepository repository,
            @Value("${pix.clients.ledger-url:http://localhost:8086}") String ledgerUrl,
            @Value("${pix.clients.spi-url:http://localhost:8083}") String spiUrl,
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.repository = repository;
        this.ledgerClient = RestClient.builder().baseUrl(ledgerUrl).build();
        this.spiClient = RestClient.builder().baseUrl(spiUrl).build();
        this.kafkaTemplate = kafkaTemplate;
    }

    public MedCase open(String rootEndToEndId, String ispb, String account, BigDecimal amount) {
        ledgerClient.post().uri("/internal/ledger/block")
                .body(Map.of("ispb", ispb, "accountNumber", account, "amount", amount))
                .retrieve().toBodilessEntity();

        MedCase med = new MedCase();
        med.setRootEndToEndId(rootEndToEndId);
        med.setRequestedAmount(amount);
        med.setStatus(MedStatus.BLOCKED);
        med.setOpenedAt(Instant.now());
        repository.save(med);

        kafkaTemplate.send(PixTopics.MED_EVENTS, Map.of(
                "type", PixEventTypes.MED_OPENED,
                "medId", med.getId(),
                "rootEndToEndId", rootEndToEndId
        ));
        return med;
    }

    public MedCase closeWithRefund(String medId, String ispb, String account) {
        MedCase med = repository.findById(medId).orElseThrow();
        String refundE2e = EndToEndIdGenerator.generate(ispb);
        spiClient.post().uri("/api/spi/refunds").body(Map.of(
                "ispb", ispb,
                "msgId", UUID.randomUUID().toString(),
                "endToEndId", refundE2e,
                "originalEndToEndId", med.getRootEndToEndId(),
                "amount", med.getRequestedAmount()
        )).retrieve().toBodilessEntity();

        ledgerClient.post().uri("/internal/ledger/debit")
                .body(Map.of("ispb", ispb, "accountNumber", account, "amount", med.getRequestedAmount()))
                .retrieve().toBodilessEntity();

        med.setRefundedAmount(med.getRequestedAmount());
        med.setStatus(MedStatus.CLOSED);
        med.setAnalysisResult("totally_accepted");
        med.setClosedAt(Instant.now());
        repository.save(med);

        kafkaTemplate.send(PixTopics.MED_EVENTS, Map.of(
                "type", PixEventTypes.REFUND_SETTLED,
                "medId", medId,
                "refundEndToEndId", refundE2e
        ));
        return med;
    }
}