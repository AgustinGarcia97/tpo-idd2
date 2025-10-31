package org.example.id2_tpo.dto;

public class ProgramCreateRequest {
    private String institucionId; // código de institución, ej: AZUL
    private String codigo;        // código de programa, ej: ING-SIS
    private String nombre;        // nombre legible

    public String getInstitucionId() {
        return institucionId;
    }

    public void setInstitucionId(String institucionId) {
        this.institucionId = institucionId;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}


