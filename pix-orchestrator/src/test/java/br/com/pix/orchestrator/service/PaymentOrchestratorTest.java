package br.com.pix.orchestrator.service;

import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.observability.PixMetrics;
import br.com.pix.orchestrator.domain.PaymentOrder;
import br.com.pix.orchestrator.domain.PaymentStatus;
import br.com.pix.orchestrator.integration.ServiceClients;
import br.com.pix.orchestrator.repo.PaymentOrderRepository;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentOrchestratorTest {

    @Mock
    private PaymentOrderRepository paymentOrderRepository;
    @Mock
    private ServiceClients clients;
    @Mock
    private OutboxPublisher outboxPublisher;
    @Mock
    private PixMetrics metrics;
    @Mock
    private Timer.Sample timerSample;

    private PaymentOrchestrator orchestrator;

    @BeforeEach
    void setUp() {
        orchestrator = new PaymentOrchestrator(paymentOrderRepository, clients, outboxPublisher, metrics);
    }

    @Test
    void idempotencyReturnsExistingOrder() {
        PaymentOrder existing = new PaymentOrder();
        existing.setStatus(PaymentStatus.SETTLED);
        when(paymentOrderRepository.findByIdempotencyKey("idem-1")).thenReturn(Optional.of(existing));

        PaymentOrder result = orchestrator.initiatePayment(
                "idem-1", "12345678", "0001", "payee", new BigDecimal("10"), PaymentPriority.PAGPRI);

        assertEquals(PaymentStatus.SETTLED, result.getStatus());
        verify(metrics).idempotencyReplay();
    }

    @Test
    void initiatesNewPaymentThroughPipeline() {
        when(paymentOrderRepository.findByIdempotencyKey(any())).thenReturn(Optional.empty());
        when(paymentOrderRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(metrics.startSettlementTimer()).thenReturn(timerSample);
        when(clients.lookupKey("payee")).thenReturn(Map.of(
                "ispb", "87654321",
                "accountNumber", "9999"
        ));
        when(clients.sendPayment(any())).thenReturn(Map.of("status", "SENT"));

        PaymentOrder result = orchestrator.initiatePayment(
                "new-idem", "12345678", "0001", "payee", new BigDecimal("25.00"), PaymentPriority.PAGPRI);

        assertEquals(PaymentStatus.SETTLED, result.getStatus());
        verify(clients).debit(eq("12345678"), eq("0001"), eq(new BigDecimal("25.00")));
        verify(outboxPublisher).enqueue(eq(br.com.pix.common.kafka.PixTopics.PAYMENT_EVENTS), any());
    }
}