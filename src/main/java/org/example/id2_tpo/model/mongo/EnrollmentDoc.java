package org.example.id2_tpo.model.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Map;

@Document(collection = "enrollments")
public class EnrollmentDoc {
    @Id
    private String id;
    private String postulanteId;
    private String institucionId;
    private String programId;
    private String status; // completa
    private String contratoUrl;
    private Map<String, Object> datosContrato;
    private Map<String, Object> datosAlumno; // personales al momento de inscripción
    private Map<String, Object> datosAcademicos; // antecedentes académicos

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getContratoUrl() {
        return contratoUrl;
    }

    public void setContratoUrl(String contratoUrl) {
        this.contratoUrl = contratoUrl;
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


