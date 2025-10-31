package org.example.id2_tpo.service;

import org.example.id2_tpo.dto.ApplicationCreateRequest;
import org.example.id2_tpo.dto.AttachmentRequest;
import org.example.id2_tpo.dto.ApplicationPartialUpdateRequest;
import org.example.id2_tpo.model.mongo.ApplicationDoc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.data.neo4j.core.Neo4jClient;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.List;
import java.util.Set;

@Service
public class ApplicationMgmtService {

    private final MongoTemplate mongoTemplate;
    private final StringRedisTemplate redisTemplate;
    private final Neo4jClient neo4jClient;
    private final Map<String, String> inMemoryStatus = new java.util.concurrent.ConcurrentHashMap<>();

    public ApplicationMgmtService(MongoTemplate mongoTemplate, StringRedisTemplate redisTemplate, Neo4jClient neo4jClient) {
        this.mongoTemplate = mongoTemplate;
        this.redisTemplate = redisTemplate;
        this.neo4jClient = neo4jClient;
    }

    public String initiate(String documento, String email, String institucionId) {
        String key = buildRedisKey(documento, institucionId);
        String applicationId = UUID.randomUUID().toString();
        String value = encodeValue("postulando", applicationId);
        try {
            Boolean created = redisTemplate.opsForValue()
                    .setIfAbsent(key, value);
            if (Boolean.FALSE.equals(created)) {
                throw new IllegalStateException("Postulación ya iniciada");
            }
        } catch (Exception ex) {
            String prev = inMemoryStatus.putIfAbsent(key, value);
            if (prev != null) {
                throw new IllegalStateException("Postulación ya iniciada");
            }
        }
        return applicationId;
    }

    public String initiate(String documento, String email, String institucionId, String programId) {
        String specificKey = buildRedisKey(documento, institucionId) + ":" + ((programId == null || programId.isBlank()) ? "default" : programId);
        String applicationId = UUID.randomUUID().toString();
        String value = encodeValue("postulando", applicationId);
        try {
            Boolean created = redisTemplate.opsForValue().setIfAbsent(specificKey, value);
            if (Boolean.FALSE.equals(created)) {
                throw new IllegalStateException("Postulación ya iniciada");
            }
        } catch (Exception ex) {
            String prev = inMemoryStatus.putIfAbsent(specificKey, value);
            if (prev != null) {
                throw new IllegalStateException("Postulación ya iniciada");
            }
        }
        return applicationId;
    }

    public String getStatus(String documento) {
        // Para simplificar: buscamos por documento sin institución
        // En real, sería documento+institucionId
        // String patternKey = "postulacion:" + documento + ":*"; // not used in MVP
        // StringRedisTemplate no soporta scan sencillo; usaremos una clave básica
        String key = "postulacion:" + documento + ":default";
        try {
            String raw = redisTemplate.opsForValue().get(key);
            return raw != null ? decodeStatus(raw) : "desconocido";
        } catch (Exception ex) {
            String raw = inMemoryStatus.get(key);
            return raw != null ? decodeStatus(raw) : "desconocido";
        }
    }

    public String getStatusFor(String documento, String institucionId) {
        String key = buildRedisKey(documento, institucionId);
        try {
            String raw = redisTemplate.opsForValue().get(key);
            return raw != null ? decodeStatus(raw) : null;
        } catch (Exception ex) {
            String raw = inMemoryStatus.get(key);
            return raw != null ? decodeStatus(raw) : null;
        }
    }

    public String getStatusFor(String documento, String institucionId, String programId) {
        String specificKey = buildRedisKey(documento, institucionId) + ":" + ((programId == null || programId.isBlank()) ? "default" : programId);
        try {
            String raw = redisTemplate.opsForValue().get(specificKey);
            return raw != null ? decodeStatus(raw) : null;
        } catch (Exception ex) {
            String raw = inMemoryStatus.get(specificKey);
            return raw != null ? decodeStatus(raw) : null;
        }
    }

    public void ensureDefaultFromSpecific(String documento, String institucionId) {
        // ya no sincronizamos clave default
    }

    public void ensureDefaultFromSpecific(String documento, String institucionId, String programId) {
        // ya no sincronizamos clave default
    }

    public String create(ApplicationCreateRequest req, String institucionId) {
        ApplicationDoc doc = new ApplicationDoc();
        doc.setApplicationId(req.getApplicationId() != null ? req.getApplicationId() : UUID.randomUUID().toString());
        doc.setInstitucionId(institucionId);
        if (req.getPostulante() != null) {
            ApplicationDoc.Applicant applicant = new ApplicationDoc.Applicant();
            applicant.setNombre(req.getPostulante().getNombre());
            applicant.setApellido(req.getPostulante().getApellido());
            applicant.setDocumento(req.getPostulante().getDocumento());
            doc.setApplicant(applicant);
        }
        doc.setRespuestas(req.getRespuestas());
        doc.setStatus("completa");
        if (req.getAdjuntos() != null) {
            for (ApplicationCreateRequest.AttachmentDto a : req.getAdjuntos()) {
                ApplicationDoc.Attachment att = new ApplicationDoc.Attachment();
                att.setNombre(a.getNombre());
                att.setUrl(a.getUrl());
                doc.getAdjuntos().add(att);
            }
        }
        ApplicationDoc saved = mongoTemplate.insert(doc, "applications");
        String documento = doc.getApplicant() != null ? doc.getApplicant().getDocumento() : "";
        String redisKey = buildRedisKey(documento, institucionId);
        String value = encodeValue("completa", doc.getApplicationId());
        try {
            redisTemplate.opsForValue().set(redisKey, value);
        } catch (Exception ex) {
            inMemoryStatus.put(redisKey, value);
        }
        return saved.getId();
    }

    public String create(ApplicationCreateRequest req) {
        // Upsert por applicationId para evitar duplicados (postulando vs completa)
        String logicalId = (req.getApplicationId() != null && !req.getApplicationId().isBlank()) ? req.getApplicationId() : UUID.randomUUID().toString();
        Query q = new Query(Criteria.where("applicationId").is(logicalId));
        ApplicationDoc existing = mongoTemplate.findOne(q, ApplicationDoc.class, "applications");
        ApplicationDoc target;
        if (existing != null) {
            Update u = new Update();
            u.set("institucionId", req.getInstitucionId());
            u.set("programId", req.getProgramId());
            if (req.getPostulante() != null) {
                u.set("applicant.nombre", req.getPostulante().getNombre());
                u.set("applicant.apellido", req.getPostulante().getApellido());
                u.set("applicant.documento", req.getPostulante().getDocumento());
            }
            if (req.getRespuestas() != null) { u.set("respuestas", req.getRespuestas()); }
            u.set("status", "completa");
            if (req.getAdjuntos() != null) {
                for (ApplicationCreateRequest.AttachmentDto a : req.getAdjuntos()) {
                    ApplicationDoc.Attachment att = new ApplicationDoc.Attachment();
                    att.setNombre(a.getNombre());
                    att.setUrl(a.getUrl());
                    u.push("adjuntos", att);
                }
            }
            mongoTemplate.updateFirst(q, u, "applications");
            target = mongoTemplate.findOne(q, ApplicationDoc.class, "applications");
        } else {
            ApplicationDoc doc = new ApplicationDoc();
            doc.setApplicationId(logicalId);
            doc.setInstitucionId(req.getInstitucionId());
            doc.setProgramId(req.getProgramId());
            if (req.getPostulante() != null) {
                ApplicationDoc.Applicant applicant = new ApplicationDoc.Applicant();
                applicant.setNombre(req.getPostulante().getNombre());
                applicant.setApellido(req.getPostulante().getApellido());
                applicant.setDocumento(req.getPostulante().getDocumento());
                doc.setApplicant(applicant);
            }
            doc.setRespuestas(req.getRespuestas());
            doc.setStatus("completa");
            if (req.getAdjuntos() != null) {
                for (ApplicationCreateRequest.AttachmentDto a : req.getAdjuntos()) {
                    ApplicationDoc.Attachment att = new ApplicationDoc.Attachment();
                    att.setNombre(a.getNombre());
                    att.setUrl(a.getUrl());
                    doc.getAdjuntos().add(att);
                }
            }
            target = mongoTemplate.insert(doc, "applications");
        }
        String documento = target.getApplicant() != null ? target.getApplicant().getDocumento() : "";
        String specificKey = buildRedisKey(documento, req.getInstitucionId()) + ":" + ((req.getProgramId() == null || req.getProgramId().isBlank()) ? "default" : req.getProgramId());
        String value = encodeValue("completa", logicalId);
        try {
            redisTemplate.opsForValue().set(specificKey, value);
        } catch (Exception ex) {
            inMemoryStatus.put(specificKey, value);
        }
        String nombre = target.getApplicant() != null ? target.getApplicant().getNombre() : null;
        String apellido = target.getApplicant() != null ? target.getApplicant().getApellido() : null;
        mirrorToGraph(documento, req.getProgramId(), req.getInstitucionId(), nombre, apellido);
        return target.getId();
    }

    public Optional<ApplicationDoc> getById(String id) {
        ApplicationDoc doc = mongoTemplate.findById(id, ApplicationDoc.class, "applications");
        return Optional.ofNullable(doc);
    }

    public Optional<ApplicationDoc> getByApplicationId(String applicationId) {
        Query q = new Query(Criteria.where("applicationId").is(applicationId));
        ApplicationDoc doc = mongoTemplate.findOne(q, ApplicationDoc.class, "applications");
        return Optional.ofNullable(doc);
    }

    public Optional<ApplicationDoc> attach(String applicationId, AttachmentRequest request) {
        ApplicationDoc.Attachment att = new ApplicationDoc.Attachment();
        att.setNombre(request.getNombre());
        att.setUrl(request.getUrl());
        Query q = new Query(Criteria.where("_id").is(applicationId));
        Update u = new Update().push("adjuntos", att);
        var write = mongoTemplate.updateFirst(q, u, "applications");
        if (write.getModifiedCount() > 0) {
            return Optional.ofNullable(mongoTemplate.findById(applicationId, ApplicationDoc.class, "applications"));
        }
        return Optional.empty();
    }

    public List<ApplicationDoc> listApplications(String institucionId, String programId, String estado) {
        Query q = new Query();
        if (institucionId != null && !institucionId.isBlank()) {
            q.addCriteria(Criteria.where("institucionId").is(institucionId));
        }
        if (programId != null && !programId.isBlank()) {
            q.addCriteria(Criteria.where("programId").is(programId));
        }
        if (estado != null && !estado.isBlank()) {
            q.addCriteria(Criteria.where("status").is(estado));
        }
        return mongoTemplate.find(q, ApplicationDoc.class, "applications");
    }

    public ApplicationDoc upsertPartial(ApplicationPartialUpdateRequest req) {
        // Buscar por applicationId (campo lógico), no por _id
        Query q = new Query(Criteria.where("applicationId").is(req.getApplicationId()));
        ApplicationDoc existing = mongoTemplate.findOne(q, ApplicationDoc.class, "applications");
        if (existing == null) {
            ApplicationDoc doc = new ApplicationDoc();
            doc.setApplicationId(req.getApplicationId());
            doc.setInstitucionId(req.getInstitucionId());
            doc.setProgramId(req.getProgramId());
            if (req.getPostulante() != null) {
                ApplicationDoc.Applicant a = new ApplicationDoc.Applicant();
                Object nombre = req.getPostulante().get("nombre");
                Object apellido = req.getPostulante().get("apellido");
                Object documento = req.getPostulante().get("documento");
                a.setNombre(nombre != null ? String.valueOf(nombre) : null);
                a.setApellido(apellido != null ? String.valueOf(apellido) : null);
                a.setDocumento(documento != null ? String.valueOf(documento) : null);
                doc.setApplicant(a);
            }
            doc.setRespuestas(req.getRespuestas());
            doc.setStatus("postulando");
            return mongoTemplate.insert(doc, "applications");
        } else {
            Update u = new Update();
            if (req.getInstitucionId() != null) u.set("institucionId", req.getInstitucionId());
            if (req.getProgramId() != null) u.set("programId", req.getProgramId());
            if (req.getPostulante() != null) {
                if (req.getPostulante().get("nombre") != null) u.set("applicant.nombre", req.getPostulante().get("nombre"));
                if (req.getPostulante().get("apellido") != null) u.set("applicant.apellido", req.getPostulante().get("apellido"));
                if (req.getPostulante().get("documento") != null) u.set("applicant.documento", req.getPostulante().get("documento"));
            }
            if (req.getRespuestas() != null) {
                for (Map.Entry<String, Object> e : req.getRespuestas().entrySet()) {
                    u.set("respuestas." + e.getKey(), e.getValue());
                }
            }
            mongoTemplate.updateFirst(q, u, "applications");
            return mongoTemplate.findOne(q, ApplicationDoc.class, "applications");
        }
    }

    private String buildRedisKey(String documento, String institucionId) {
        String inst = (institucionId == null || institucionId.isBlank()) ? "default" : institucionId;
        return "postulacion:" + documento + ":" + inst;
    }

    public String getExistingApplicationId(String documento, String institucionId) {
        String key = buildRedisKey(documento, institucionId);
        try {
            String raw = redisTemplate.opsForValue().get(key);
            return raw != null ? decodeApplicationId(raw) : null;
        } catch (Exception ex) {
            String raw = inMemoryStatus.get(key);
            return raw != null ? decodeApplicationId(raw) : null;
        }
    }

    public String getExistingApplicationId(String documento, String institucionId, String programId) {
        String specificKey = buildRedisKey(documento, institucionId) + ":" + ((programId == null || programId.isBlank()) ? "default" : programId);
        try {
            String raw = redisTemplate.opsForValue().get(specificKey);
            return raw != null ? decodeApplicationId(raw) : null;
        } catch (Exception ex) {
            String raw = inMemoryStatus.get(specificKey);
            return raw != null ? decodeApplicationId(raw) : null;
        }
    }

    private String encodeValue(String status, String applicationId) {
        return status + "|" + (applicationId == null ? "" : applicationId);
    }

    private String decodeStatus(String raw) {
        int p = raw.indexOf('|');
        return p >= 0 ? raw.substring(0, p) : raw;
    }

    private String decodeApplicationId(String raw) {
        int p = raw.indexOf('|');
        return p >= 0 && p + 1 < raw.length() ? raw.substring(p + 1) : null;
    }

    private void mirrorToGraph(String documento, String programCode, String institucionCode, String nombre, String apellido) {
        if (documento == null || documento.isBlank() || programCode == null || programCode.isBlank() || institucionCode == null || institucionCode.isBlank()) {
            return;
        }
        try {
            neo4jClient.query("MERGE (i:Institucion {codigo:$i})")
                    .bind(institucionCode).to("i").run();
            neo4jClient.query("MERGE (p:Programa {codigo:$p})")
                    .bind(programCode).to("p").run();
            neo4jClient.query("MATCH (p:Programa {codigo:$p}), (i:Institucion {codigo:$i}) MERGE (p)-[:PERTENECE_A]->(i)")
                    .bind(programCode).to("p").bind(institucionCode).to("i").run();
            neo4jClient.query("MERGE (pst:Postulante {documento:$d}) ON CREATE SET pst.nombre=$n, pst.apellido=$a ON MATCH SET pst.nombre=coalesce(pst.nombre,$n), pst.apellido=coalesce(pst.apellido,$a)")
                    .bind(documento).to("d").bind(nombre).to("n").bind(apellido).to("a").run();
            neo4jClient.query("MATCH (pst:Postulante {documento:$d}), (p:Programa {codigo:$p}) MERGE (pst)-[:POSTULA_A]->(p)")
                    .bind(documento).to("d").bind(programCode).to("p").run();
        } catch (Exception ignored) {
            // En MVP, fallas en grafo no deben romper el flujo principal
        }
    }

    public void forcePutStatus(String documento, String institucionId, String programId, String status, String applicationId) {
        String specificKey = buildRedisKey(documento, institucionId) + ":" + ((programId == null || programId.isBlank()) ? "default" : programId);
        String value = encodeValue(status, applicationId);
        try {
            redisTemplate.opsForValue().set(specificKey, value);
        } catch (Exception ex) {
            inMemoryStatus.put(specificKey, value);
        }
    }

    public String[] findAnyByDocumento(String documento) {

        try {
            Set<String> keys = redisTemplate.keys("postulacion:" + documento + ":*");
            if (keys != null) {
                for (String k : keys) {
                    String raw = redisTemplate.opsForValue().get(k);
                    if (raw != null) {
                        return new String[] { decodeStatus(raw), decodeApplicationId(raw) };
                    }
                }
            }
        } catch (Exception ignore)  {
            //ERROR
        }
        for (var e : inMemoryStatus.entrySet()) {
            if (e.getKey().startsWith("postulacion:" + documento + ":")) {
                String raw = e.getValue();
                if (raw != null) {
                    return new String[] { decodeStatus(raw), decodeApplicationId(raw) };
                }
            }
        }
        return new String[] { null, null };
    }
}


