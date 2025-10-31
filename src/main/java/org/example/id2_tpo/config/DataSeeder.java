package org.example.id2_tpo.config;

import org.example.id2_tpo.model.mongo.InstitutionDoc;
import org.example.id2_tpo.repository.InstitutionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    private final InstitutionRepository institutionRepository;

    public DataSeeder(InstitutionRepository institutionRepository) {
        this.institutionRepository = institutionRepository;
    }

    @Override
    public void run(String... args) {
        try {
            if (institutionRepository.count() == 0) {
                InstitutionDoc azul = new InstitutionDoc();
                azul.setNombre("Colegio Azul");
                azul.setCodigo("AZUL");
                InstitutionDoc.Config cfgA = new InstitutionDoc.Config();
                cfgA.setLogoUrl("https://example.com/logo-azul.png");
                cfgA.setColores(Map.of("primary", "#0044cc"));
                cfgA.setTextos(Map.of("bienvenida", "Bienvenido al Colegio Azul"));
                azul.setConfig(cfgA);

                InstitutionDoc verde = new InstitutionDoc();
                verde.setNombre("Instituto Verde");
                verde.setCodigo("VERDE");
                InstitutionDoc.Config cfgV = new InstitutionDoc.Config();
                cfgV.setLogoUrl("https://example.com/logo-verde.png");
                cfgV.setColores(Map.of("primary", "#008000"));
                cfgV.setTextos(Map.of("bienvenida", "Bienvenido al Instituto Verde"));
                verde.setConfig(cfgV);

                institutionRepository.save(azul);
                institutionRepository.save(verde);
            }
        } catch (Exception ignored) {
            // No bloquear el arranque por errores de seed en entorno de desarrollo
        }
    }
}


