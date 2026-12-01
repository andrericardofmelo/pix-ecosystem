package br.com.pix.orchestrator.repo;

import br.com.pix.orchestrator.domain.OutboxEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OutboxEventRepository extends MongoRepository<OutboxEvent, String> {

    List<OutboxEvent> findTop50ByPublishedFalseOrderByCreatedAtAsc();
}