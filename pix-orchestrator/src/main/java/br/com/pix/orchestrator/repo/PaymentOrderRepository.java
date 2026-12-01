package br.com.pix.orchestrator.repo;

import br.com.pix.orchestrator.domain.PaymentOrder;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PaymentOrderRepository extends MongoRepository<PaymentOrder, String> {

    Optional<PaymentOrder> findByEndToEndId(String endToEndId);

    Optional<PaymentOrder> findByIdempotencyKey(String idempotencyKey);
}