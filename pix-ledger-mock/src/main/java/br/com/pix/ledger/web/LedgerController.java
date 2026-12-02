package br.com.pix.ledger.web;

import br.com.pix.ledger.domain.LedgerAccount;
import br.com.pix.ledger.service.LedgerService;
import br.com.pix.ledger.web.dto.CreateAccountRequest;
import br.com.pix.ledger.web.dto.MovementRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/ledger")
@RequiredArgsConstructor
public class LedgerController {

    private final LedgerService ledgerService;

    @PostMapping("/accounts")
    public LedgerAccount create(@Valid @RequestBody CreateAccountRequest request) {
        return ledgerService.ensureAccount(request.ispb(), request.accountNumber(), request.initialBalance());
    }

    @PostMapping("/debit")
    public void debit(@Valid @RequestBody MovementRequest request) {
        ledgerService.debit(request.ispb(), request.accountNumber(), request.amount());
    }

    @PostMapping("/credit")
    public void credit(@Valid @RequestBody MovementRequest request) {
        ledgerService.credit(request.ispb(), request.accountNumber(), request.amount());
    }

    @PostMapping("/block")
    public void block(@Valid @RequestBody MovementRequest request) {
        ledgerService.block(request.ispb(), request.accountNumber(), request.amount());
    }
}