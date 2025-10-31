package org.example.id2_tpo.dto;

import java.util.Map;

public class EnrollmentCreateRequest {
    private String postulanteId;
    private String institucionId;
    private String programId;
    private Map<String, Object> datosContrato;
    private Map<String, Object> datosAlumno;
    private Map<String, Object> datosAcademicos;

    public String getPostulanteId() {
        return postulanteId;
    }

    public void setPostulanteId(String postulanteId) {
        this.postulanteId = postulanteId;
    }

    public String getInstitucionId() {
        return institucionId;
    }

    public void setInstitucionId(String institucionId) {
        this.institucionId = institucionId;
    }

    public String getProgramId() {
        return programId;
    }

    public void setProgramId(String programId) {
        this.programId = programId;
    }

    public Map<String, Object> getDatosContrato() {
        return datosContrato;
    }

    public void setDatosContrato(Map<String, Object> datosContrato) {
        this.datosContrato = datosContrato;
    }

    public Map<String, Object> getDatosAlumno() {
        return datosAlumno;
    }

    public void setDatosAlumno(Map<String, Object> datosAlumno) {
        this.datosAlumno = datosAlumno;
    }

    public Map<String, Object> getDatosAcademicos() {
        return datosAcademicos;
    }

    public void setDatosAcademicos(Map<String, Object> datosAcademicos) {
        this.datosAcademicos = datosAcademicos;
    }
}


