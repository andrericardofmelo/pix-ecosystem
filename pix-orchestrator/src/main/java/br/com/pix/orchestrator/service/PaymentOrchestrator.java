package br.com.pix.orchestrator.service;

import br.com.pix.common.events.PixEventTypes;
import br.com.pix.common.ids.EndToEndIdGenerator;
import br.com.pix.common.kafka.PixTopics;
import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.observability.PixMetrics;
import br.com.pix.orchestrator.domain.PaymentOrder;
import br.com.pix.orchestrator.domain.PaymentStatus;
import br.com.pix.orchestrator.integration.ServiceClients;
import br.com.pix.orchestrator.repo.PaymentOrderRepository;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentOrchestrator {

    private final PaymentOrderRepository paymentOrderRepository;
    private final ServiceClients clients;
    private final OutboxPublisher outboxPublisher;
    private final PixMetrics metrics;

    public PaymentOrchestrator(PaymentOrderRepository paymentOrderRepository, ServiceClients clients,
                               OutboxPublisher outboxPublisher, PixMetrics metrics) {
        this.paymentOrderRepository = paymentOrderRepository;
        this.clients = clients;
        this.outboxPublisher = outboxPublisher;
        this.metrics = metrics;
    }

    public PaymentOrder initiatePayment(String idempotencyKey, String payerIspb, String payerAccount,
                                        String payeeKey, BigDecimal amount, PaymentPriority priority) {
        if (idempotencyKey != null) {
            var existing = paymentOrderRepository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                metrics.idempotencyReplay();
                return existing.get();
            }
        }

        metrics.paymentInitiated();
        Timer.Sample timer = metrics.startSettlementTimer();

        PaymentOrder order = new PaymentOrder();
        order.setIdempotencyKey(idempotencyKey);
        order.setPayerIspb(payerIspb);
        order.setPayerAccount(payerAccount);
        order.setPayeeKey(payeeKey);
        order.setAmount(amount);
        order.setStatus(PaymentStatus.INITIATED);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());
        order.setEndToEndId(EndToEndIdGenerator.generate(payerIspb));
        paymentOrderRepository.save(order);

        Map<String, Object> dict = clients.lookupKey(payeeKey);
        order.setPayeeIspb(String.valueOf(dict.get("ispb")));
        order.setPayeeAccount(String.valueOf(dict.get("accountNumber")));
        order.setStatus(PaymentStatus.DICT_RESOLVED);
        paymentOrderRepository.save(order);

        clients.debit(payerIspb, payerAccount, amount);
        order.setStatus(PaymentStatus.DEBITED);
        paymentOrderRepository.save(order);

        String msgId = UUID.randomUUID().toString();
        Map<String, Object> spiRequest = Map.of(
                "ispb", payerIspb,
                "msgId", msgId,
                "endToEndId", order.getEndToEndId(),
                "debtorIspb", payerIspb,
                "creditorIspb", order.getPayeeIspb(),
                "amount", amount,
                "priority", priority.name()
        );
        clients.sendPayment(spiRequest);
        order.setStatus(PaymentStatus.SENT_TO_SPI);
        order.setUpdatedAt(Instant.now());
        paymentOrderRepository.save(order);

        order.setStatus(PaymentStatus.SETTLED);
        order.setUpdatedAt(Instant.now());
        paymentOrderRepository.save(order);

        outboxPublisher.enqueue(PixTopics.PAYMENT_EVENTS, Map.of(
                "type", PixEventTypes.PAYMENT_SETTLED,
                "endToEndId", order.getEndToEndId(),
                "amount", amount
        ));
        metrics.recordSettlement(timer);
        return order;
    }
}