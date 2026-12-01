package br.com.pix.spi.repo;

import br.com.pix.spi.domain.SpiMessageDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SpiMessageRepository extends MongoRepository<SpiMessageDocument, String> {

    Optional<SpiMessageDocument> findByEndToEndId(String endToEndId);
}