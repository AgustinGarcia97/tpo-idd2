package org.example.id2_tpo.controller;

import org.example.id2_tpo.dto.InstitutionConfigDto;
import org.example.id2_tpo.dto.InstitutionCreateRequest;
import org.example.id2_tpo.model.mongo.InstitutionDoc;
import org.example.id2_tpo.service.InstitutionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class InstitutionController {

    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @GetMapping("/institucion/{id}/config")
    public ResponseEntity<InstitutionConfigDto> obtenerConfig(@PathVariable String id) {
        return institutionService.getConfig(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    

    @PostMapping("/institucion")
    public ResponseEntity<Map<String, String>> crearInstitucion(@RequestBody InstitutionCreateRequest request) {
        String id = institutionService.create(request);
        Map<String, String> body = new HashMap<>();
        body.put("id", id);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/institucion/{id}/postulaciones")
    public ResponseEntity<Map<String, Object>> listarPostulaciones(@PathVariable String id, @RequestParam(required = false) String estado) {
        Map<String, Object> body = new HashMap<>();
        body.put("institucionId", id);
        body.put("estado", estado);
        body.put("postulaciones", institutionService.listApplications(id, estado));
        return ResponseEntity.ok(body);
    }

    @GetMapping("/instituciones")
    public ResponseEntity<java.util.List<InstitutionDoc>> listarInstituciones() {
        return ResponseEntity.ok(institutionService.listInstitutions());
    }
}


