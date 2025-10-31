package org.example.id2_tpo.controller;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.example.id2_tpo.model.mongo.ApplicationDoc;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class GraphController {

    private final Neo4jClient neo4jClient;
    private final MongoTemplate mongoTemplate;

    public GraphController(Neo4jClient neo4jClient, MongoTemplate mongoTemplate) {
        this.neo4jClient = neo4jClient;
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping("/relaciones/postulante/{documento}/programas")
    public ResponseEntity<Map<String, Object>> programasPorPostulante(@PathVariable String documento) {
        var result = neo4jClient.query(
                        "MATCH (:Postulante {documento:$doc})-[:POSTULA_A]->(p:Programa) " +
                        "RETURN collect(DISTINCT p.codigo) AS programas")
                .bind(documento).to("doc")
                .fetch().one().orElse(Map.of("programas", List.of()));

        Map<String, Object> body = new HashMap<>();
        body.put("documento", documento);
        body.put("programas", result.getOrDefault("programas", List.of()));
        return ResponseEntity.ok(body);
    }

    // Sync applicant names from Mongo applications to Neo4j Postulante nodes
    @PostMapping("/sync/graph/postulantes")
    public ResponseEntity<Map<String, Object>> syncApplicantsToGraph() {
        var apps = mongoTemplate.findAll(ApplicationDoc.class, "applications");
        int updated = 0;
        for (ApplicationDoc a : apps) {
            try {
                if (a.getApplicant() == null) continue;
                String d = a.getApplicant().getDocumento();
                if (d == null || d.isBlank()) continue;
                String n = a.getApplicant().getNombre();
                String ap = a.getApplicant().getApellido();
                neo4jClient.query("MERGE (pst:Postulante {documento:$d}) ON CREATE SET pst.nombre=$n, pst.apellido=$a ON MATCH SET pst.nombre=coalesce(pst.nombre,$n), pst.apellido=coalesce(pst.apellido,$a)")
                        .bind(d).to("d").bind(n).to("n").bind(ap).to("a").run();
                updated++;
            } catch (Exception ignored) {}
        }
        return ResponseEntity.ok(Map.of("updated", updated, "total", apps.size()));
    }

    @GetMapping("/relaciones/postulante/{documento}/instituciones")
    public ResponseEntity<Map<String, Object>> institucionesPorPostulante(@PathVariable String documento) {
        var result = neo4jClient.query(
                        "MATCH (:Postulante {documento:$doc})-[:POSTULA_A]->(:Programa)-[:PERTENECE_A]->(i:Institucion) " +
                        "RETURN collect(DISTINCT i.codigo) AS instituciones")
                .bind(documento).to("doc")
                .fetch().one().orElse(Map.of("instituciones", List.of()));

        Map<String, Object> body = new HashMap<>();
        body.put("documento", documento);
        body.put("instituciones", result.getOrDefault("instituciones", List.of()));
        return ResponseEntity.ok(body);
    }

    @GetMapping("/relaciones/institucion/{institucionId}/postulantes")
    public ResponseEntity<Map<String, Object>> postulantesPorInstitucion(@PathVariable String institucionId) {
        var result = neo4jClient.query(
                        "MATCH (pst:Postulante)-[:POSTULA_A]->(:Programa)-[:PERTENECE_A]->(i:Institucion {codigo:$inst}) " +
                        "RETURN collect(DISTINCT pst.documento) AS postulantes")
                .bind(institucionId).to("inst")
                .fetch().one().orElse(Map.of("postulantes", List.of()));

        Map<String, Object> body = new HashMap<>();
        body.put("institucion", institucionId);
        body.put("postulantes", result.getOrDefault("postulantes", List.of()));
        return ResponseEntity.ok(body);
    }

    // Enrolments (INSCRIPTO_EN / ESTUDIA_EN)
    @GetMapping("/relaciones/inscripto/postulante/{documento}")
    public ResponseEntity<Map<String, Object>> inscripcionesPorPostulante(@PathVariable String documento) {
        var r1 = neo4jClient.query(
                        "MATCH (:Postulante {documento:$doc})-[:INSCRIPTO_EN]->(p:Programa) " +
                        "RETURN collect(DISTINCT p.codigo) AS programas")
                .bind(documento).to("doc")
                .fetch().one().orElse(Map.of("programas", List.of()));

        var r2 = neo4jClient.query(
                        "MATCH (:Postulante {documento:$doc})-[:INSCRIPTO_EN]->(:Programa)-[:PERTENECE_A]->(i:Institucion) " +
                        "RETURN collect(DISTINCT i.codigo) AS instituciones")
                .bind(documento).to("doc")
                .fetch().one().orElse(Map.of("instituciones", List.of()));

        Map<String, Object> body = new HashMap<>();
        body.put("documento", documento);
        body.put("programas", r1.getOrDefault("programas", List.of()));
        body.put("instituciones", r2.getOrDefault("instituciones", List.of()));
        return ResponseEntity.ok(body);
    }

    @GetMapping("/relaciones/inscripto/institucion/{institucionId}/postulantes")
    public ResponseEntity<Map<String, Object>> inscriptosPorInstitucion(@PathVariable String institucionId) {
        var result = neo4jClient.query(
                        "MATCH (pst:Postulante)-[:INSCRIPTO_EN]->(:Programa)-[:PERTENECE_A]->(i:Institucion {codigo:$inst}) " +
                        "RETURN collect(DISTINCT pst.documento) AS postulantes")
                .bind(institucionId).to("inst")
                .fetch().one().orElse(Map.of("postulantes", List.of()));

        Map<String, Object> body = new HashMap<>();
        body.put("institucion", institucionId);
        body.put("postulantes", result.getOrDefault("postulantes", List.of()));
        return ResponseEntity.ok(body);
    }

    // Programas que pertenecen a una institución
    @GetMapping("/relaciones/institucion/{institucionId}/programas")
    public ResponseEntity<Map<String, Object>> programasPorInstitucion(@PathVariable String institucionId) {
        var result = neo4jClient.query(
                        "MATCH (p:Programa)-[:PERTENECE_A]->(i:Institucion {codigo:$inst}) " +
                        "RETURN collect(DISTINCT p.codigo) AS programas")
                .bind(institucionId).to("inst")
                .fetch().one().orElse(Map.of("programas", List.of()));
        Map<String, Object> body = new HashMap<>();
        body.put("institucion", institucionId);
        body.put("programas", result.getOrDefault("programas", List.of()));
        return ResponseEntity.ok(body);
    }

    // Postulantes por programa (POSTULA_A)
    @GetMapping("/relaciones/programa/{programId}/postulantes")
    public ResponseEntity<Map<String, Object>> postulantesPorPrograma(@PathVariable String programId) {
        var result = neo4jClient.query(
                        "MATCH (pst:Postulante)-[:POSTULA_A]->(p:Programa {codigo:$p}) " +
                        "RETURN collect(DISTINCT pst.documento) AS postulantes")
                .bind(programId).to("p")
                .fetch().one().orElse(Map.of("postulantes", List.of()));
        Map<String, Object> body = new HashMap<>();
        body.put("programa", programId);
        body.put("postulantes", result.getOrDefault("postulantes", List.of()));
        return ResponseEntity.ok(body);
    }

    // Inscriptos por programa (INSCRIPTO_EN)
    @GetMapping("/relaciones/inscripto/programa/{programId}/postulantes")
    public ResponseEntity<Map<String, Object>> inscriptosPorPrograma(@PathVariable String programId) {
        var result = neo4jClient.query(
                        "MATCH (pst:Postulante)-[:INSCRIPTO_EN]->(p:Programa {codigo:$p}) " +
                        "RETURN collect(DISTINCT pst.documento) AS postulantes")
                .bind(programId).to("p")
                .fetch().one().orElse(Map.of("postulantes", List.of()));
        Map<String, Object> body = new HashMap<>();
        body.put("programa", programId);
        body.put("postulantes", result.getOrDefault("postulantes", List.of()));
        return ResponseEntity.ok(body);
    }

    // Overview: all relations for Admin landing
    @GetMapping("/relaciones/todas")
    public ResponseEntity<Map<String, Object>> todasLasRelaciones() {
        // Postulante -> Programa (POSTULA_A)
        var rPP = neo4jClient.query(
                        "MATCH (pst:Postulante)-[:POSTULA_A]->(p:Programa) " +
                        "RETURN collect({documento:pst.documento, nombre:coalesce(pst.nombre,'') , programa:p.codigo}) AS relaciones")
                .fetch().one().orElse(Map.of("relaciones", List.of()));

        // Postulante -> Institucion (via Programa)
        var rPI = neo4jClient.query(
                        "MATCH (pst:Postulante)-[:POSTULA_A]->(:Programa)-[:PERTENECE_A]->(i:Institucion) " +
                        "RETURN collect({documento:pst.documento, nombre:coalesce(pst.nombre,'') , institucion:i.codigo}) AS relaciones")
                .fetch().one().orElse(Map.of("relaciones", List.of()));

        // Programa -> Institucion
        var rPrI = neo4jClient.query(
                        "MATCH (p:Programa)-[:PERTENECE_A]->(i:Institucion) " +
                        "RETURN collect({programa:p.codigo, institucion:i.codigo}) AS relaciones")
                .fetch().one().orElse(Map.of("relaciones", List.of()));

        // INSCRIPTO_EN: Postulante -> Programa
        var rIP = neo4jClient.query(
                        "MATCH (pst:Postulante)-[:INSCRIPTO_EN]->(p:Programa) " +
                        "RETURN collect({documento:pst.documento, nombre:coalesce(pst.nombre,'') , programa:p.codigo}) AS relaciones")
                .fetch().one().orElse(Map.of("relaciones", List.of()));

        // INSCRIPTO_EN: Postulante -> Institucion (via Programa)
        var rII = neo4jClient.query(
                        "MATCH (pst:Postulante)-[:INSCRIPTO_EN]->(:Programa)-[:PERTENECE_A]->(i:Institucion) " +
                        "RETURN collect({documento:pst.documento, nombre:coalesce(pst.nombre,'') , institucion:i.codigo}) AS relaciones")
                .fetch().one().orElse(Map.of("relaciones", List.of()));

        Map<String, Object> body = new HashMap<>();
        body.put("postulantePrograma", rPP.getOrDefault("relaciones", List.of()));
        body.put("postulanteInstitucion", rPI.getOrDefault("relaciones", List.of()));
        body.put("programaInstitucion", rPrI.getOrDefault("relaciones", List.of()));
        body.put("inscriptoPrograma", rIP.getOrDefault("relaciones", List.of()));
        body.put("inscriptoInstitucion", rII.getOrDefault("relaciones", List.of()));
        return ResponseEntity.ok(body);
    }
}


