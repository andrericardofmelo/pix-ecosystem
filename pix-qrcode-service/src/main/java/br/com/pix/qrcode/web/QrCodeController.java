package br.com.pix.qrcode.web;

import br.com.pix.qrcode.service.BrCodeService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/qrcode")
public class QrCodeController {

    private final BrCodeService brCodeService;

    public QrCodeController(BrCodeService brCodeService) {
        this.brCodeService = brCodeService;
    }

    @PostMapping("/static")
    public Map<String, String> staticQr(@RequestBody StaticRequest request) {
        return Map.of(
                "brcode", brCodeService.staticQr(request.key(), request.merchantName(), request.city())
        );
    }

    @PostMapping("/dynamic")
    public Map<String, String> dynamicQr(@RequestBody DynamicRequest request) {
        String txid = request.txid() == null ? brCodeService.newTxId() : request.txid();
        return Map.of(
                "txid", txid,
                "brcode", brCodeService.dynamicQr(request.key(), request.merchantName(), request.city(), request.amount(), txid)
        );
    }

    public record StaticRequest(String key, String merchantName, String city) {
    }

    public record DynamicRequest(String key, String merchantName, String city, BigDecimal amount, String txid) {
    }
}