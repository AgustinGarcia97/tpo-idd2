package org.example.id2_tpo.dto;

import java.util.Map;

public class ApplicationPartialUpdateRequest {
    private String applicationId; // clave funcional para upsert
    private String institucionId;
    private String programId;
    private Map<String, Object> postulante; // nombre, apellido, documento, email, etc.
    private Map<String, Object> respuestas; // campos libres

    public String getApplicationId() { return applicationId; }
    public void setApplicationId(String applicationId) { this.applicationId = applicationId; }

    public String getInstitucionId() { return institucionId; }
    public void setInstitucionId(String institucionId) { this.institucionId = institucionId; }

    public String getProgramId() { return programId; }
    public void setProgramId(String programId) { this.programId = programId; }

    public Map<String, Object> getPostulante() { return postulante; }
    public void setPostulante(Map<String, Object> postulante) { this.postulante = postulante; }

    public Map<String, Object> getRespuestas() { return respuestas; }
    public void setRespuestas(Map<String, Object> respuestas) { this.respuestas = respuestas; }
}



