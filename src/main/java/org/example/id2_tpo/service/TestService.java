package org.example.id2_tpo.service;

import lombok.AllArgsConstructor;
import org.example.id2_tpo.model.mongo.User;
import org.example.id2_tpo.repository.TestRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service// donde se hacen las operaciones a las DDBB
@AllArgsConstructor //genera constructor que inicializa testrepository
public class TestService {


    private TestRepository testRepository;


    public Optional<User> getUserById(int id_user) {
        return testRepository.findById(id_user); //Operacion Get en DB
    }
}
