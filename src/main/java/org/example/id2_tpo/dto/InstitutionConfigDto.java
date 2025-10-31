package org.example.id2_tpo.dto;

import java.util.Map;

public class InstitutionConfigDto {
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


