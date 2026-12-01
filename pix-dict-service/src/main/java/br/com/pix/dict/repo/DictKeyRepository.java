package br.com.pix.dict.repo;

import br.com.pix.dict.domain.DictKeyDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface DictKeyRepository extends MongoRepository<DictKeyDocument, String> {

    Optional<DictKeyDocument> findByKeyValue(String keyValue);
}