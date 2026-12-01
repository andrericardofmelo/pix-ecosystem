package br.com.pix.ledger.service;

import br.com.pix.common.error.PixErrorCode;
import br.com.pix.common.error.PixException;
import br.com.pix.ledger.domain.LedgerAccount;
import br.com.pix.ledger.repo.LedgerAccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class LedgerService {

    private final LedgerAccountRepository repository;

    public LedgerService(LedgerAccountRepository repository) {
        this.repository = repository;
    }

    public LedgerAccount ensureAccount(String ispb, String accountNumber, BigDecimal initialBalance) {
        return repository.findByAccountNumberAndIspb(accountNumber, ispb).orElseGet(() -> {
            LedgerAccount account = new LedgerAccount();
            account.setIspb(ispb);
            account.setAccountNumber(accountNumber);
            account.setBalance(initialBalance);
            account.setBlocked(BigDecimal.ZERO);
            return repository.save(account);
        });
    }

    public void debit(String ispb, String accountNumber, BigDecimal amount) {
        LedgerAccount account = repository.findByAccountNumberAndIspb(accountNumber, ispb)
                .orElseThrow(() -> new PixException(PixErrorCode.VALIDATION_ERROR, "Conta inexistente"));
        BigDecimal available = account.getBalance().subtract(account.getBlocked());
        if (available.compareTo(amount) < 0) {
            throw new PixException(PixErrorCode.INSUFFICIENT_BALANCE, "Saldo insuficiente");
        }
        account.setBalance(account.getBalance().subtract(amount));
        repository.save(account);
    }

    public void credit(String ispb, String accountNumber, BigDecimal amount) {
        LedgerAccount account = ensureAccount(ispb, accountNumber, BigDecimal.ZERO);
        account.setBalance(account.getBalance().add(amount));
        repository.save(account);
    }

    public void block(String ispb, String accountNumber, BigDecimal amount) {
        LedgerAccount account = repository.findByAccountNumberAndIspb(accountNumber, ispb)
                .orElseThrow(() -> new PixException(PixErrorCode.VALIDATION_ERROR, "Conta inexistente"));
        account.setBlocked(account.getBlocked().add(amount));
        repository.save(account);
    }

    public void releaseBlock(String ispb, String accountNumber, BigDecimal amount) {
        LedgerAccount account = repository.findByAccountNumberAndIspb(accountNumber, ispb)
                .orElseThrow(() -> new PixException(PixErrorCode.VALIDATION_ERROR, "Conta inexistente"));
        account.setBlocked(account.getBlocked().subtract(amount).max(BigDecimal.ZERO));
        repository.save(account);
    }
}