package br.com.pix.ledger.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Getter
@Setter
@Document("ledger_accounts")
public class LedgerAccount {

    @Id
    private String id;
    private String accountNumber;
    private String ispb;
    private BigDecimal balance;
    private BigDecimal blocked;
}