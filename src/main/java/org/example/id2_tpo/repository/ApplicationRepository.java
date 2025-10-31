package org.example.id2_tpo.repository;

import org.example.id2_tpo.model.mongo.ApplicationDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ApplicationRepository extends MongoRepository<ApplicationDoc, String> {
    List<ApplicationDoc> findByInstitucionId(String institucionId);
    List<ApplicationDoc> findByInstitucionIdAndStatus(String institucionId, String status);
}


