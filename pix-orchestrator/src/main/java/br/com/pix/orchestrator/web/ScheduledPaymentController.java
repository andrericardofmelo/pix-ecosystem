package br.com.pix.orchestrator.web;

import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.orchestrator.domain.PaymentOrder;
import br.com.pix.orchestrator.service.PaymentOrchestrator;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class ScheduledPaymentController {

    private final PaymentOrchestrator paymentOrchestrator;

    public ScheduledPaymentController(PaymentOrchestrator paymentOrchestrator) {
        this.paymentOrchestrator = paymentOrchestrator;
    }

    @PostMapping("/scheduled")
    public PaymentOrder scheduled(@RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
                                  @RequestBody PaymentController.PayRequest request) {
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