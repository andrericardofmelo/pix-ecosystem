package br.com.pix.spi.web;

import br.com.pix.common.api.OperationStatusResponse;
import br.com.pix.common.api.SpiSendResponse;
import br.com.pix.common.spi.SpiChannel;
import br.com.pix.spi.service.SpiMessageService;
import br.com.pix.spi.web.dto.PaymentRequest;
import br.com.pix.spi.web.dto.RefundRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/spi")
@RequiredArgsConstructor
public class SpiController {

    private final SpiMessageService spiMessageService;

    @PostMapping("/payments")
    public SpiSendResponse sendPayment(@Valid @RequestBody PaymentRequest request) {
        spiMessageService.sendPacs008(
                request.ispb(),
                request.msgId(),
                request.endToEndId(),
                request.debtorIspb(),
                request.creditorIspb(),
                request.amount(),
                request.priority()
        );
        return new SpiSendResponse("SENT", request.endToEndId());
    }

    @PostMapping("/refunds")
    public SpiSendResponse refund(@Valid @RequestBody RefundRequest request) {
        spiMessageService.sendPacs004Refund(
                request.ispb(),
                request.msgId(),
                request.endToEndId(),
                request.originalEndToEndId(),
                request.amount()
        );
        return new SpiSendResponse("SENT", request.endToEndId());
    }

    @PostMapping("/connectivity")
    public OperationStatusResponse connectivity(
            @RequestParam String ispb,
            @RequestParam String msgId,
            @RequestParam(defaultValue = "CPM") SpiChannel channel) {
        spiMessageService.connectivityTest(ispb, msgId, channel);
        return new OperationStatusResponse("SENT");
    }
}