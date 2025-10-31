package org.example.id2_tpo.model.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Map;

@Document(collection = "institutions")
public class InstitutionDoc {
    @Id
    private String id;
    private String nombre;
    @Indexed(unique = true)
    private String codigo;
    private Config config;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Config getConfig() {
        return config;
    }

    public void setConfig(Config config) {
        this.config = config;
    }

    public static class Config {
        private String logoUrl;
        private Map<String, String> colores;
        private Map<String, String> textos;

        public String getLogoUrl() {
            return logoUrl;
        }

        public void setLogoUrl(String logoUrl) {
            this.logoUrl = logoUrl;
        }

        public Map<String, String> getColores() {
            return colores;
        }

        public void setColores(Map<String, String> colores) {
            this.colores = colores;
        }

        public Map<String, String> getTextos() {
            return textos;
        }

        public void setTextos(Map<String, String> textos) {
            this.textos = textos;
        }
    }
}


