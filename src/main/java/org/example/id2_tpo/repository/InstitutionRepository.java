package org.example.id2_tpo.repository;

import org.example.id2_tpo.model.mongo.InstitutionDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InstitutionRepository extends MongoRepository<InstitutionDoc, String> {
}


