package br.com.pix.orchestrator.web;

import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.orchestrator.domain.PaymentOrder;
import br.com.pix.orchestrator.service.PaymentOrchestrator;
import br.com.pix.orchestrator.web.dto.PayRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentOrchestrator paymentOrchestrator;

    @PostMapping
    public PaymentOrder pay(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PayRequest request) {
        var priority = Objects.requireNonNullElse(request.priority(), PaymentPriority.PAGPRI);
        return paymentOrchestrator.initiatePayment(
                idempotencyKey,
                request.payerIspb(),
                request.payerAccount(),
                request.payeeKey(),
                request.amount(),
                priority
        );
    }
}