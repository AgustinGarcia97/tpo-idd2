package org.example.id2_tpo.controller;

import org.example.id2_tpo.dto.ProgramCreateRequest;
import org.example.id2_tpo.dto.ProgramAttachRequest;
import org.example.id2_tpo.model.mongo.ProgramDoc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.neo4j.core.Neo4jClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.index.IndexInfo;

@RestController
@RequestMapping("/api/v1")
public class ProgramController {

    private final MongoTemplate mongoTemplate;
    private final Neo4jClient neo4jClient;

    public ProgramController(MongoTemplate mongoTemplate, Neo4jClient neo4jClient) {
        this.mongoTemplate = mongoTemplate;
        this.neo4jClient = neo4jClient;
    }

    @GetMapping("/institucion/{institucionId}/programas")
    public ResponseEntity<List<ProgramDoc>> listByInstitution(@PathVariable String institucionId) {
        return ResponseEntity.ok(mongoTemplate.find(new Query(Criteria.where("institucionId").is(institucionId)), ProgramDoc.class, "programs"));
    }

    @GetMapping("/programas/{programId}")
    public ResponseEntity<ProgramDoc> getById(@PathVariable String programId) {
        ProgramDoc doc = mongoTemplate.findById(programId, ProgramDoc.class, "programs");
        return doc != null ? ResponseEntity.ok(doc) : ResponseEntity.notFound().build();
    }

    @GetMapping("/programas")
    public ResponseEntity<List<ProgramDoc>> listAll(@RequestParam(required = false) String institucionId) {
        if (institucionId == null || institucionId.isBlank()) {
            return ResponseEntity.ok(mongoTemplate.findAll(ProgramDoc.class, "programs"));
        }
        return ResponseEntity.ok(mongoTemplate.find(new Query(Criteria.where("institucionId").is(institucionId)), ProgramDoc.class, "programs"));
    }

    // Distinct catalog by codigo (first nombre wins)
    @GetMapping("/catalogo/programas")
    public ResponseEntity<List<Map<String, String>>> distinctCatalog() {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.group("$codigo").first("$nombre").as("nombre"),
                Aggregation.project("nombre").and("$_id").as("codigo"),
                Aggregation.sort(Sort.by(Sort.Direction.ASC, "codigo"))
        );
        @SuppressWarnings("unchecked")
        AggregationResults<Map<String, Object>> res = mongoTemplate.aggregate(agg, "programs", (Class<Map<String, Object>>)(Class<?>) (Class<?>) Map.class);
        List<Map<String, String>> out = res.getMappedResults().stream().map((Map<String, Object> m) -> {
            Map<String, String> r = new HashMap<>();
            r.put("codigo", String.valueOf(m.get("codigo")));
            r.put("nombre", String.valueOf(m.get("nombre")));
            return r;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(out);
    }

    @PostMapping("/programas")
    public ResponseEntity<Map<String, String>> create(@RequestBody ProgramCreateRequest request) {
        try {
            // dev-migration: si aún existe índice único por 'codigo', eliminarlo
            try {
                for (IndexInfo ii : mongoTemplate.indexOps("programs").getIndexInfo()) {
                    if ("codigo".equals(ii.getName())) { mongoTemplate.indexOps("programs").dropIndex("codigo"); break; }
                }
            } catch (Exception ignored) {}
            ProgramDoc doc = new ProgramDoc();
            doc.setInstitucionId(request.getInstitucionId());
            doc.setCodigo(request.getCodigo());
            doc.setNombre(request.getNombre());
            ProgramDoc saved = mongoTemplate.insert(doc, "programs");
            mirrorProgramInstitution(saved.getCodigo(), saved.getInstitucionId());
            Map<String, String> body = new HashMap<>();
            body.put("id", saved.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(body);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // Attach an existing program code to an institution (reuses nombre from any existing record)
    @PostMapping("/institucion/{institucionId}/programas/adjuntar")
    public ResponseEntity<?> attach(@PathVariable String institucionId, @RequestBody ProgramAttachRequest req) {
        if (req.getCodigo() == null || req.getCodigo().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "codigo requerido"));
        }
        // dev-migration: eliminar índice único antiguo si persiste
        try {
            for (IndexInfo ii : mongoTemplate.indexOps("programs").getIndexInfo()) {
                if ("codigo".equals(ii.getName())) { mongoTemplate.indexOps("programs").dropIndex("codigo"); break; }
            }
        } catch (Exception ignored) {}
        ProgramDoc any = mongoTemplate.findOne(new Query(Criteria.where("codigo").is(req.getCodigo())), ProgramDoc.class, "programs");
        if (any == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "codigo inexistente"));
        }
        boolean existsInInst = mongoTemplate.exists(new Query(Criteria.where("institucionId").is(institucionId).and("codigo").is(req.getCodigo())), ProgramDoc.class, "programs");
        if (existsInInst) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "ya existe en institucion"));
        }
        ProgramDoc doc = new ProgramDoc();
        doc.setInstitucionId(institucionId);
        doc.setCodigo(req.getCodigo());
        doc.setNombre(any.getNombre());
        ProgramDoc saved = mongoTemplate.insert(doc, "programs");
        mirrorProgramInstitution(saved.getCodigo(), saved.getInstitucionId());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", saved.getId()));
    }

    // Bulk sync existing programs (Mongo) to Neo4j graph
    @PostMapping("/sync/graph/programas")
    public ResponseEntity<Map<String, Object>> syncProgramsToGraph() {
        List<ProgramDoc> all = mongoTemplate.findAll(ProgramDoc.class, "programs");
        int ok = 0;
        for (ProgramDoc p : all) {
            try { mirrorProgramInstitution(p.getCodigo(), p.getInstitucionId()); ok++; } catch (Exception ignored) {}
        }
        return ResponseEntity.ok(Map.of("synced", ok, "total", all.size()));
    }

    private void mirrorProgramInstitution(String programCode, String institucionCode) {
        if (programCode == null || programCode.isBlank() || institucionCode == null || institucionCode.isBlank()) return;
        try {
            neo4jClient.query("MERGE (i:Institucion {codigo:$i})").bind(institucionCode).to("i").run();
            neo4jClient.query("MERGE (p:Programa {codigo:$p})").bind(programCode).to("p").run();
            neo4jClient.query("MATCH (p:Programa {codigo:$p}),(i:Institucion {codigo:$i}) MERGE (p)-[:PERTENECE_A]->(i)")
                    .bind(programCode).to("p").bind(institucionCode).to("i").run();
        } catch (Exception ignored) {}
    }
}


