package br.com.pix.qrcode.web;

import br.com.pix.qrcode.service.BrCodeService;
import br.com.pix.qrcode.web.dto.BrCodeResponse;
import br.com.pix.qrcode.web.dto.DynamicQrRequest;
import br.com.pix.qrcode.web.dto.StaticQrRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qrcode")
@RequiredArgsConstructor
public class QrCodeController {

    private final BrCodeService brCodeService;

    @PostMapping("/static")
    public BrCodeResponse staticQr(@Valid @RequestBody StaticQrRequest request) {
        String brcode = brCodeService.staticQr(request.key(), request.merchantName(), request.city());
        return BrCodeResponse.staticOnly(brcode);
    }

    @PostMapping("/dynamic")
    public BrCodeResponse dynamicQr(@Valid @RequestBody DynamicQrRequest request) {
        String txid = request.txid() != null ? request.txid() : brCodeService.newTxId();
        String brcode = brCodeService.dynamicQr(
                request.key(), request.merchantName(), request.city(), request.amount(), txid);
        return BrCodeResponse.dynamic(brcode, txid);
    }
}