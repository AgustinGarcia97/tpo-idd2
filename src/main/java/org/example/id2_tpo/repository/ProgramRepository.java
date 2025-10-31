package org.example.id2_tpo.repository;

import org.example.id2_tpo.model.mongo.ProgramDoc;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProgramRepository extends MongoRepository<ProgramDoc, String> {
    List<ProgramDoc> findByInstitucionId(String institucionId);
}


