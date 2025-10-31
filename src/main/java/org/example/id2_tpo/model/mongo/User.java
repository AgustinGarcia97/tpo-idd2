package org.example.id2_tpo.model.mongo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
// @Data -> Evitas poner setters y getters
//@NoArgsConstructor -> Crea un constructor vacio
//@AllArgsConstructor -> Crea un constructor con todos los atributos
public class User {
    @Id
    private Integer id;
    private String name;

    // Constructors, getters, setters
    public User() {}

    public User(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
