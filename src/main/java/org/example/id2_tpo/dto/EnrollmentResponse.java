package org.example.id2_tpo.dto;

public class EnrollmentResponse {
    private String enrollmentId;
    private String status;
    private String contratoUrl;

    public EnrollmentResponse() {
    }

    public EnrollmentResponse(String enrollmentId, String status, String contratoUrl) {
        this.enrollmentId = enrollmentId;
        this.status = status;
        this.contratoUrl = contratoUrl;
    }

    public String getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(String enrollmentId) {
        this.enrollmentId = enrollmentId;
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
}


