package com.alexgit95.santatrackr.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** Lit la table statique des capitales à la demande, sans la conserver en mémoire. */
@Component
public class CapitalCatalog {

    private static final String RESOURCE = "capitals.csv";

    public List<Capital> load() {
        List<Capital> capitals = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new ClassPathResource(RESOURCE).getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(";");
                capitals.add(new Capital(parts[0].trim(), parts[1].trim(),
                        Double.parseDouble(parts[2]), Double.parseDouble(parts[3])));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture impossible de " + RESOURCE, e);
        }
        return capitals;
    }
}
