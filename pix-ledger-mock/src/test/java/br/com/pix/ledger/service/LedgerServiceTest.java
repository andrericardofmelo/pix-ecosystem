package br.com.pix.ledger.service;

import br.com.pix.common.error.PixException;
import br.com.pix.ledger.domain.LedgerAccount;
import br.com.pix.ledger.repo.LedgerAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LedgerServiceTest {

    @Mock
    private LedgerAccountRepository repository;

    private LedgerService ledgerService;

    @BeforeEach
    void setUp() {
        ledgerService = new LedgerService(repository);
    }

    @Test
    void debitReducesBalance() {
        LedgerAccount account = account("12345678", "0001", "100.00", "0");
        when(repository.findByAccountNumberAndIspb("0001", "12345678")).thenReturn(Optional.of(account));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        ledgerService.debit("12345678", "0001", new BigDecimal("40.00"));

        assertEquals(new BigDecimal("60.00"), account.getBalance());
    }

    @Test
    void debitFailsWhenInsufficientBalance() {
        LedgerAccount account = account("12345678", "0001", "10.00", "0");
        when(repository.findByAccountNumberAndIspb("0001", "12345678")).thenReturn(Optional.of(account));

        assertThrows(PixException.class, () -> ledgerService.debit("12345678", "0001", new BigDecimal("50")));
    }

    @Test
    void ensureAccountCreatesWhenMissing() {
        when(repository.findByAccountNumberAndIspb("0001", "12345678")).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(i -> {
            LedgerAccount saved = i.getArgument(0);
            return saved;
        });

        LedgerAccount created = ledgerService.ensureAccount("12345678", "0001", new BigDecimal("500"));

        ArgumentCaptor<LedgerAccount> captor = ArgumentCaptor.forClass(LedgerAccount.class);
        verify(repository).save(captor.capture());
        assertEquals(new BigDecimal("500"), created.getBalance());
    }

    private static LedgerAccount account(String ispb, String number, String balance, String blocked) {
        LedgerAccount account = new LedgerAccount();
        account.setIspb(ispb);
        account.setAccountNumber(number);
        account.setBalance(new BigDecimal(balance));
        account.setBlocked(new BigDecimal(blocked));
        return account;
    }
}