package br.com.pix.orchestrator.web;

import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.orchestrator.domain.PaymentOrder;
import br.com.pix.orchestrator.service.PaymentOrchestrator;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentOrchestrator paymentOrchestrator;

    public PaymentController(PaymentOrchestrator paymentOrchestrator) {
        this.paymentOrchestrator = paymentOrchestrator;
    }

    @PostMapping
    public PaymentOrder pay(@RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
                            @RequestBody PayRequest request) {
        return paymentOrchestrator.initiatePayment(
                idempotencyKey,
                request.payerIspb(),
                request.payerAccount(),
                request.payeeKey(),
                request.amount(),
                request.priority() == null ? PaymentPriority.PAGPRI : request.priority()
        );
    }

    public record PayRequest(
            String payerIspb,
            String payerAccount,
            String payeeKey,
            BigDecimal amount,
            PaymentPriority priority
    ) {
    }
}