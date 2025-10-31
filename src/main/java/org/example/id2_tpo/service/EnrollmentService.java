package org.example.id2_tpo.service;

import org.example.id2_tpo.dto.EnrollmentCreateRequest;
import org.example.id2_tpo.dto.EnrollmentResponse;
import org.example.id2_tpo.model.mongo.ApplicationDoc;
import org.example.id2_tpo.model.mongo.EnrollmentDoc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Service
public class EnrollmentService {

    private final MongoTemplate mongoTemplate;
    private final Neo4jClient neo4jClient;

    public EnrollmentService(MongoTemplate mongoTemplate, Neo4jClient neo4jClient) {
        this.mongoTemplate = mongoTemplate;
        this.neo4jClient = neo4jClient;
    }

    public EnrollmentResponse create(EnrollmentCreateRequest req) {
        EnrollmentDoc doc = new EnrollmentDoc();
        doc.setPostulanteId(req.getPostulanteId());
        doc.setInstitucionId(req.getInstitucionId());
        doc.setProgramId(req.getProgramId());
        doc.setStatus("completa");
        doc.setDatosContrato(req.getDatosContrato());
        doc.setDatosAlumno(req.getDatosAlumno());
        doc.setDatosAcademicos(req.getDatosAcademicos());
        EnrollmentDoc saved = mongoTemplate.insert(doc, "enrollments");
        // Espejo de inscripción en Neo4j: Postulante pasa a ser Alumno del Programa/Institución
        try {
            ApplicationDoc app = mongoTemplate.findById(req.getPostulanteId(), ApplicationDoc.class, "applications");
            String documento = (app != null && app.getApplicant() != null) ? app.getApplicant().getDocumento() : null;
            if (documento != null && !documento.isBlank() && req.getProgramId() != null && req.getInstitucionId() != null) {
                neo4jClient.query("MERGE (i:Institucion {codigo:$i})")
                        .bind(req.getInstitucionId()).to("i").run();
                neo4jClient.query("MERGE (p:Programa {codigo:$p})")
                        .bind(req.getProgramId()).to("p").run();
                neo4jClient.query("MATCH (p:Programa {codigo:$p}), (i:Institucion {codigo:$i}) MERGE (p)-[:PERTENECE_A]->(i)")
                        .bind(req.getProgramId()).to("p").bind(req.getInstitucionId()).to("i").run();
                String nombre = (app != null && app.getApplicant() != null) ? app.getApplicant().getNombre() : null;
                String apellido = (app != null && app.getApplicant() != null) ? app.getApplicant().getApellido() : null;
                neo4jClient.query("MERGE (pst:Postulante {documento:$d}) ON CREATE SET pst.nombre=$n, pst.apellido=$a ON MATCH SET pst.nombre=coalesce(pst.nombre,$n), pst.apellido=coalesce(pst.apellido,$a)")
                        .bind(documento).to("d").bind(nombre).to("n").bind(apellido).to("a").run();
                neo4jClient.query("MATCH (pst:Postulante {documento:$d}), (p:Programa {codigo:$p}) MERGE (pst)-[:INSCRIPTO_EN]->(p)")
                        .bind(documento).to("d").bind(req.getProgramId()).to("p").run();
                neo4jClient.query("MATCH (pst:Postulante {documento:$d}), (i:Institucion {codigo:$i}) MERGE (pst)-[:ESTUDIA_EN]->(i)")
                        .bind(documento).to("d").bind(req.getInstitucionId()).to("i").run();
            }
        } catch (Exception ignored) {
            // En MVP, errores de grafo no deben romper el flujo
        }
        return new EnrollmentResponse(saved.getId(), saved.getStatus(), saved.getContratoUrl());
    }

    public Optional<EnrollmentResponse> get(String id) {
        EnrollmentDoc d = mongoTemplate.findById(id, EnrollmentDoc.class, "enrollments");
        return Optional.ofNullable(d).map(x -> new EnrollmentResponse(x.getId(), x.getStatus(), x.getContratoUrl()));
    }

    public void startContractGeneration(String id) {
        EnrollmentDoc d = mongoTemplate.findById(id, EnrollmentDoc.class, "enrollments");
        if (d != null) {
            d.setContratoUrl("https://example.com/contratos/" + d.getId() + ".pdf");
            mongoTemplate.save(d, "enrollments");
        }
    }

    public List<EnrollmentDoc> list(String institucionId, String programId) {
        Query q = new Query();
        if (institucionId != null && !institucionId.isBlank()) {
            q.addCriteria(Criteria.where("institucionId").is(institucionId));
        }
        if (programId != null && !programId.isBlank()) {
            q.addCriteria(Criteria.where("programId").is(programId));
        }
        return mongoTemplate.find(q, EnrollmentDoc.class, "enrollments");
    }

    public List<Map<String, Object>> listDetailed(String institucionId, String programId) {
        List<EnrollmentDoc> base = list(institucionId, programId);
        List<Map<String, Object>> out = new ArrayList<>();
        for (EnrollmentDoc e : base) {
            ApplicationDoc app = mongoTemplate.findById(e.getPostulanteId(), ApplicationDoc.class, "applications");
            String nombre = app != null && app.getApplicant() != null ? app.getApplicant().getNombre() : null;
            String apellido = app != null && app.getApplicant() != null ? app.getApplicant().getApellido() : null;
            String documento = app != null && app.getApplicant() != null ? app.getApplicant().getDocumento() : null;
            String prog = app != null ? app.getProgramId() : e.getProgramId();
            String inst = app != null ? app.getInstitucionId() : e.getInstitucionId();
            java.util.Map<String, Object> row = new java.util.HashMap<>();
            row.put("id", e.getId());
            row.put("status", e.getStatus());
            row.put("programId", prog);
            row.put("institucionId", inst);
            row.put("postulanteId", e.getPostulanteId());
            row.put("nombre", nombre);
            row.put("apellido", apellido);
            row.put("documento", documento);
            out.add(row);
        }
        return out;
    }
}


