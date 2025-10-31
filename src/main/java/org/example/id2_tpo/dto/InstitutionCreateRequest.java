package org.example.id2_tpo.dto;

public class InstitutionCreateRequest {
    private String nombre;
    private String codigo;
    private InstitutionConfigDto config;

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

    public InstitutionConfigDto getConfig() {
        return config;
    }

    public void setConfig(InstitutionConfigDto config) {
        this.config = config;
    }
}


