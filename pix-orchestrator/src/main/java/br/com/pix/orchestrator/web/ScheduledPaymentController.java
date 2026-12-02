package br.com.pix.orchestrator.web;

import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.orchestrator.domain.PaymentOrder;
import br.com.pix.orchestrator.service.PaymentOrchestrator;
import br.com.pix.orchestrator.web.dto.PayRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class ScheduledPaymentController {

    private final PaymentOrchestrator paymentOrchestrator;

    @PostMapping("/scheduled")
    public PaymentOrder scheduled(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PayRequest request) {
        return paymentOrchestrator.initiatePayment(
                idempotencyKey,
                request.payerIspb(),
                request.payerAccount(),
                request.payeeKey(),
                request.amount(),
                PaymentPriority.PAGAGD
        );
    }
}