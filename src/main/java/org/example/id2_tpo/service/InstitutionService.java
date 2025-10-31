package org.example.id2_tpo.service;

import org.example.id2_tpo.dto.InstitutionConfigDto;
import org.example.id2_tpo.dto.InstitutionCreateRequest;
import org.example.id2_tpo.model.mongo.ApplicationDoc;
import org.example.id2_tpo.model.mongo.InstitutionDoc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InstitutionService {

    private final MongoTemplate mongoTemplate;
    private final StringRedisTemplate redisTemplate;

    public InstitutionService(MongoTemplate mongoTemplate, StringRedisTemplate redisTemplate) {
        this.mongoTemplate = mongoTemplate;
        this.redisTemplate = redisTemplate;
    }

    public Optional<InstitutionConfigDto> getConfig(String id) {
        InstitutionDoc found = mongoTemplate.findById(id, InstitutionDoc.class, "institutions");
        return java.util.Optional.ofNullable(found).map(doc -> {
            InstitutionConfigDto dto = new InstitutionConfigDto();
            if (doc.getConfig() != null) {
                dto.setLogoUrl(doc.getConfig().getLogoUrl());
                dto.setColores(doc.getConfig().getColores());
                dto.setTextos(doc.getConfig().getTextos());
            }
            return dto;
        });
    }

    

    public String create(InstitutionCreateRequest req) {
        InstitutionDoc doc = new InstitutionDoc();
        doc.setNombre(req.getNombre());
        doc.setCodigo(req.getCodigo());
        if (req.getConfig() != null) {
            InstitutionDoc.Config cfg = new InstitutionDoc.Config();
            cfg.setLogoUrl(req.getConfig().getLogoUrl());
            cfg.setColores(req.getConfig().getColores());
            cfg.setTextos(req.getConfig().getTextos());
            doc.setConfig(cfg);
        }
        InstitutionDoc saved = mongoTemplate.insert(doc, "institutions");
        return saved.getId();
    }

    public List<ApplicationSummary> listApplications(String institucionId, String estado) {
        // En applications guardamos el código (ej: AZUL), pero aquí recibimos el _id de Mongo.
        // Buscamos la institución y usamos su código para filtrar; si no existe, usamos el valor recibido tal cual.
        InstitutionDoc inst = mongoTemplate.findById(institucionId, InstitutionDoc.class, "institutions");
        String codigo = inst != null ? inst.getCodigo() : institucionId;
        if ("postulando".equalsIgnoreCase(estado)) {
            // Listamos desde Redis claves específicas: postulacion:{dni}:{codigo}:{programa}
            String pattern = "postulacion:*:" + codigo + ":*";
            java.util.Set<String> keys = redisTemplate.keys(pattern);
            java.util.List<ApplicationSummary> out = new java.util.ArrayList<>();
            if (keys != null) {
                for (String k : keys) {
                    String raw = redisTemplate.opsForValue().get(k);
                    if (raw != null && decodeStatus(raw).equals("postulando")) {
                        String appId = decodeApplicationId(raw);
                        // Intentar obtener datos del postulante desde Mongo por applicationId (borrador guardado en inicio)
                        ApplicationDoc doc = mongoTemplate.findOne(new Query(Criteria.where("applicationId").is(appId)), ApplicationDoc.class, "applications");
                        String nombre = doc != null && doc.getApplicant() != null ? doc.getApplicant().getNombre() : null;
                        String apellido = doc != null && doc.getApplicant() != null ? doc.getApplicant().getApellido() : null;
                        String documento = doc != null && doc.getApplicant() != null ? doc.getApplicant().getDocumento() : null;
                        String programId = doc != null ? doc.getProgramId() : null;
                        out.add(new ApplicationSummary(appId, "postulando", documento, nombre, apellido, programId));
                    }
                }
            }
            return out;
        }
        Query q = new Query(Criteria.where("institucionId").is(codigo));
        if (estado != null && !estado.isBlank()) {
            q.addCriteria(Criteria.where("status").is(estado));
        }
        java.util.List<ApplicationDoc> docs = mongoTemplate.find(q, ApplicationDoc.class, "applications");
        return docs.stream().map(d -> new ApplicationSummary(
                d.getId(),
                d.getStatus(),
                d.getApplicant() != null ? d.getApplicant().getDocumento() : null,
                d.getApplicant() != null ? d.getApplicant().getNombre() : null,
                d.getApplicant() != null ? d.getApplicant().getApellido() : null,
                d.getProgramId()
        )).collect(java.util.stream.Collectors.toList());
    }

    public java.util.List<InstitutionDoc> listInstitutions() {
        return mongoTemplate.findAll(InstitutionDoc.class, "institutions");
    }

    public static class ApplicationSummary {
        private final String id;
        private final String status;
        private final String documento;
        private final String nombre;
        private final String apellido;
        private final String programId;

        public ApplicationSummary(String id, String status, String documento, String nombre, String apellido, String programId) {
            this.id = id;
            this.status = status;
            this.documento = documento;
            this.nombre = nombre;
            this.apellido = apellido;
            this.programId = programId;
        }

        public String getId() {
            return id;
        }

        public String getStatus() { return status; }
        public String getDocumento() { return documento; }
        public String getNombre() { return nombre; }
        public String getApellido() { return apellido; }
        public String getProgramId() { return programId; }
    }

    private String decodeStatus(String raw) {
        int p = raw.indexOf('|');
        return p >= 0 ? raw.substring(0, p) : raw;
    }

    private String decodeApplicationId(String raw) {
        int p = raw.indexOf('|');
        return p >= 0 && p + 1 < raw.length() ? raw.substring(p + 1) : null;
    }
}


