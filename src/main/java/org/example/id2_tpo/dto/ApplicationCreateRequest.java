package org.example.id2_tpo.dto;

import java.util.List;
import java.util.Map;

public class ApplicationCreateRequest {
    private String applicationId;
    private String institucionId;
    private String programId;
    private ApplicantDto postulante;
    private Map<String, Object> respuestas;
    private List<AttachmentDto> adjuntos;

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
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

    public ApplicantDto getPostulante() {
        return postulante;
    }

    public void setPostulante(ApplicantDto postulante) {
        this.postulante = postulante;
    }

    public Map<String, Object> getRespuestas() {
        return respuestas;
    }

    public void setRespuestas(Map<String, Object> respuestas) {
        this.respuestas = respuestas;
    }

    public List<AttachmentDto> getAdjuntos() {
        return adjuntos;
    }

    public void setAdjuntos(List<AttachmentDto> adjuntos) {
        this.adjuntos = adjuntos;
    }

    public static class ApplicantDto {
        private String nombre;
        private String apellido;
        private String documento;

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public String getApellido() {
            return apellido;
        }

        public void setApellido(String apellido) {
            this.apellido = apellido;
        }

        public String getDocumento() {
            return documento;
        }

        public void setDocumento(String documento) {
            this.documento = documento;
        }
    }

    public static class AttachmentDto {
        private String nombre;
        private String url;

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }
}


