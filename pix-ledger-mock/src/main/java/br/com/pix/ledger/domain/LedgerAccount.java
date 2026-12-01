package br.com.pix.ledger.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document("ledger_accounts")
public class LedgerAccount {

    @Id
    private String id;
    private String accountNumber;
    private String ispb;
    private BigDecimal balance;
    private BigDecimal blocked;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getIspb() {
        return ispb;
    }

    public void setIspb(String ispb) {
        this.ispb = ispb;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getBlocked() {
        return blocked;
    }

    public void setBlocked(BigDecimal blocked) {
        this.blocked = blocked;
    }
}