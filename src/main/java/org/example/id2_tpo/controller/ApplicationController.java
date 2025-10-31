package org.example.id2_tpo.controller;

import org.example.id2_tpo.dto.ApplicationCreateRequest;
import org.example.id2_tpo.dto.ApplicationInitiateRequest;
import org.example.id2_tpo.dto.ApplicationInitiateResponse;
import org.example.id2_tpo.dto.AttachmentRequest;
import org.example.id2_tpo.service.ApplicationMgmtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ApplicationController {

    private final ApplicationMgmtService applicationMgmtService;

    public ApplicationController(ApplicationMgmtService applicationMgmtService) {
        this.applicationMgmtService = applicationMgmtService;
    }

    @PostMapping("/postulacion/inicio")
    public ResponseEntity<ApplicationInitiateResponse> iniciarPostulacion(@RequestBody ApplicationInitiateRequest request) {
        try {
            String applicationId = applicationMgmtService.initiate(request.getDocumento(), request.getEmail(), request.getInstitucionId(), request.getProgramId());
            ApplicationInitiateResponse response = new ApplicationInitiateResponse(applicationId, "postulando");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalStateException ex) {
            String status = applicationMgmtService.getStatus(request.getDocumento());
            String existingId = applicationMgmtService.getExistingApplicationId(request.getDocumento(), request.getInstitucionId());
            ApplicationInitiateResponse response = new ApplicationInitiateResponse(existingId, status != null ? status : "postulando");
            return ResponseEntity.ok(response);
        }
    }

    @GetMapping("/postulacion/estado/{documento}")
    public ResponseEntity<Map<String, String>> obtenerEstado(@PathVariable String documento) {
        Map<String, String> body = new HashMap<>();
        body.put("documento", documento);
        body.put("status", applicationMgmtService.getStatus(documento));
        return ResponseEntity.ok(body);
    }

    @GetMapping("/postulacion/actual")
    public ResponseEntity<Map<String, String>> obtenerActual(
            @RequestParam String documento,
            @RequestParam String institucionId,
            @RequestParam(required = false) String programId) {
        String appId = (programId == null || programId.isBlank())
                ? applicationMgmtService.getExistingApplicationId(documento, institucionId)
                : applicationMgmtService.getExistingApplicationId(documento, institucionId, programId);
        String status = applicationMgmtService.getStatusFor(documento, institucionId);
        Map<String, String> body = new HashMap<>();
        body.put("applicationId", appId);
        body.put("status", status != null ? status : "desconocido");
        return ResponseEntity.ok(body);
    }

    @PostMapping("/postulacion")
    public ResponseEntity<Map<String, String>> crearPostulacion(@RequestBody ApplicationCreateRequest request) {
        String id = applicationMgmtService.create(request);
        Map<String, String> body = new HashMap<>();
        body.put("id", id);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/postulante/{id}")
    public ResponseEntity<Map<String, Object>> obtenerExpediente(@PathVariable String id) {
        return applicationMgmtService.getById(id)
                .map(doc -> {
                    Map<String, Object> expediente = new HashMap<>();
                    expediente.put("id", doc.getId());
                    expediente.put("postulante", doc.getApplicant());
                    expediente.put("respuestas", doc.getRespuestas());
                    expediente.put("adjuntos", doc.getAdjuntos());
                    expediente.put("status", doc.getStatus());
                    expediente.put("institucionId", doc.getInstitucionId());
                    return ResponseEntity.ok(expediente);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/postulacion/{id}/documento")
    public ResponseEntity<Map<String, Object>> adjuntarDocumento(@PathVariable String id, @RequestBody AttachmentRequest request) {
        return applicationMgmtService.attach(id, request)
                .map(doc -> {
                    Map<String, Object> body = new HashMap<>();
                    body.put("postulacionId", id);
                    body.put("adjuntos", doc.getAdjuntos());
                    return ResponseEntity.ok(body);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/postulantes")
    public ResponseEntity<java.util.List<org.example.id2_tpo.model.mongo.ApplicationDoc>> listarPostulantes(
            @RequestParam(required = false) String institucionId,
            @RequestParam(required = false) String programId,
            @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(applicationMgmtService.listApplications(institucionId, programId, estado));
    }
}


