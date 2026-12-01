package br.com.pix.med.web;

import br.com.pix.med.domain.MedCase;
import br.com.pix.med.service.MedWorkflowService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/med")
public class MedController {

    private final MedWorkflowService medWorkflowService;

    public MedController(MedWorkflowService medWorkflowService) {
        this.medWorkflowService = medWorkflowService;
    }

    @PostMapping
    public MedCase open(@RequestBody OpenMedRequest request) {
        return medWorkflowService.open(request.rootEndToEndId(), request.ispb(), request.account(), request.amount());
    }

    @PostMapping("/{medId}/refund")
    public MedCase refund(@PathVariable String medId, @RequestBody RefundMedRequest request) {
        return medWorkflowService.closeWithRefund(medId, request.ispb(), request.account());
    }

    public record OpenMedRequest(String rootEndToEndId, String ispb, String account, BigDecimal amount) {
    }

    public record RefundMedRequest(String ispb, String account) {
    }
}