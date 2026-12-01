package br.com.pix.spi.web;

import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.common.spi.SpiChannel;
import br.com.pix.spi.service.SpiMessageService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/spi")
public class SpiController {

    private final SpiMessageService spiMessageService;

    public SpiController(SpiMessageService spiMessageService) {
        this.spiMessageService = spiMessageService;
    }

    @PostMapping("/payments")
    public Map<String, String> sendPayment(@RequestBody PaymentRequest request) {
        spiMessageService.sendPacs008(
                request.ispb(),
                request.msgId(),
                request.endToEndId(),
                request.debtorIspb(),
                request.creditorIspb(),
                request.amount(),
                request.priority()
        );
        return Map.of("status", "SENT", "endToEndId", request.endToEndId());
    }

    @PostMapping("/refunds")
    public Map<String, String> refund(@RequestBody RefundRequest request) {
        spiMessageService.sendPacs004Refund(
                request.ispb(),
                request.msgId(),
                request.endToEndId(),
                request.originalEndToEndId(),
                request.amount()
        );
        return Map.of("status", "SENT", "endToEndId", request.endToEndId());
    }

    @PostMapping("/connectivity")
    public Map<String, String> connectivity(@RequestParam String ispb, @RequestParam String msgId,
                                            @RequestParam(defaultValue = "CPM") SpiChannel channel) {
        spiMessageService.connectivityTest(ispb, msgId, channel);
        return Map.of("status", "SENT");
    }

    public record PaymentRequest(
            String ispb,
            String msgId,
            String endToEndId,
            String debtorIspb,
            String creditorIspb,
            BigDecimal amount,
            PaymentPriority priority
    ) {
    }

    public record RefundRequest(
            String ispb,
            String msgId,
            String endToEndId,
            String originalEndToEndId,
            BigDecimal amount
    ) {
    }
}