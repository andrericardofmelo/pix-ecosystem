package br.com.pix.ledger.web;

import br.com.pix.ledger.domain.LedgerAccount;
import br.com.pix.ledger.service.LedgerService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/internal/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping("/accounts")
    public LedgerAccount create(@RequestBody CreateAccountRequest request) {
        return ledgerService.ensureAccount(request.ispb(), request.accountNumber(), request.initialBalance());
    }

    @PostMapping("/debit")
    public void debit(@RequestBody MovementRequest request) {
        ledgerService.debit(request.ispb(), request.accountNumber(), request.amount());
    }

    @PostMapping("/credit")
    public void credit(@RequestBody MovementRequest request) {
        ledgerService.credit(request.ispb(), request.accountNumber(), request.amount());
    }

    @PostMapping("/block")
    public void block(@RequestBody MovementRequest request) {
        ledgerService.block(request.ispb(), request.accountNumber(), request.amount());
    }

    public record CreateAccountRequest(String ispb, String accountNumber, BigDecimal initialBalance) {
    }

    public record MovementRequest(String ispb, String accountNumber, BigDecimal amount) {
    }
}