package org.example.id2_tpo.controller;

import org.example.id2_tpo.dto.EnrollmentCreateRequest;
import org.example.id2_tpo.dto.EnrollmentResponse;
import org.example.id2_tpo.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/inscripcion")
    public ResponseEntity<EnrollmentResponse> crearInscripcion(@RequestBody EnrollmentCreateRequest request) {
        EnrollmentResponse response = enrollmentService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/inscripcion/{id}")
    public ResponseEntity<EnrollmentResponse> obtenerInscripcion(@PathVariable String id) {
        return enrollmentService.get(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/inscripcion/{id}/contrato")
    public ResponseEntity<Map<String, String>> generarContrato(@PathVariable String id) {
        enrollmentService.startContractGeneration(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of("enrollmentId", id, "status", "generando"));
    }

    @GetMapping("/inscripciones")
    public ResponseEntity<java.util.List<java.util.Map<String, Object>>> listarInscripciones(
            @RequestParam(required = false) String institucionId,
            @RequestParam(required = false) String programId) {
        return ResponseEntity.ok(enrollmentService.listDetailed(institucionId, programId));
    }
}


