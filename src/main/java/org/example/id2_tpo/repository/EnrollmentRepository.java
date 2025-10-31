package org.example.id2_tpo.repository;

import org.example.id2_tpo.model.mongo.EnrollmentDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EnrollmentRepository extends MongoRepository<EnrollmentDoc, String> {
}


