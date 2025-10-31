package org.example.id2_tpo.repository;

import org.example.id2_tpo.model.mongo.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository

//Se usa para operar entre api y DB
public interface TestRepository extends MongoRepository<User, Integer> {
}
