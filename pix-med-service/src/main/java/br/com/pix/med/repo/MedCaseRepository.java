package br.com.pix.med.repo;

import br.com.pix.med.domain.MedCase;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MedCaseRepository extends MongoRepository<MedCase, String> {
}