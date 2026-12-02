package br.com.pix.med.web;

import br.com.pix.med.domain.MedCase;
import br.com.pix.med.service.MedWorkflowService;
import br.com.pix.med.web.dto.OpenMedRequest;
import br.com.pix.med.web.dto.RefundMedRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/med")
@RequiredArgsConstructor
public class MedController {

    private final MedWorkflowService medWorkflowService;

    @PostMapping
    public MedCase open(@Valid @RequestBody OpenMedRequest request) {
        return medWorkflowService.open(
                request.rootEndToEndId(), request.ispb(), request.account(), request.amount());
    }

    @PostMapping("/{medId}/refund")
    public MedCase refund(@PathVariable String medId, @Valid @RequestBody RefundMedRequest request) {
        return medWorkflowService.closeWithRefund(medId, request.ispb(), request.account());
    }
}