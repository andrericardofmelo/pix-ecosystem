package br.com.pix.ledger.repo;

import br.com.pix.ledger.domain.LedgerAccount;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface LedgerAccountRepository extends MongoRepository<LedgerAccount, String> {

    Optional<LedgerAccount> findByAccountNumberAndIspb(String accountNumber, String ispb);
}