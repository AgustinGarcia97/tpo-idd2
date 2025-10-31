package org.example.id2_tpo.model.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Document(collection = "applications")
public class ApplicationDoc {
    @Id
    private String id;
    private String applicationId;
    private String institucionId;
    private String programId;
    private Applicant applicant;
    private Map<String, Object> respuestas;
    private List<Attachment> adjuntos = new ArrayList<>();
    private String status; // postulando | completa | rechazada | inscripta

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public Applicant getApplicant() {
        return applicant;
    }

    public void setApplicant(Applicant applicant) {
        this.applicant = applicant;
    }

    public Map<String, Object> getRespuestas() {
        return respuestas;
    }

    public void setRespuestas(Map<String, Object> respuestas) {
        this.respuestas = respuestas;
    }

    public List<Attachment> getAdjuntos() {
        return adjuntos;
    }

    public void setAdjuntos(List<Attachment> adjuntos) {
        this.adjuntos = adjuntos;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public static class Applicant {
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

    public static class Attachment {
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


