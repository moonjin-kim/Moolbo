package com.study.opsagent.infra.catalog;

import com.study.opsagent.domain.catalog.CatalogDomain;
import com.study.opsagent.domain.catalog.OpsAgentCatalog;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.yaml.snakeyaml.Yaml;

public class ResourceCatalogLoader {

    private final ResourcePatternResolver resourcePatternResolver;
    private final Yaml yaml = new Yaml();

    public ResourceCatalogLoader(ResourcePatternResolver resourcePatternResolver) {
        this.resourcePatternResolver = resourcePatternResolver;
    }

    public OpsAgentCatalog load() {
        try {
            Resource[] resources = resourcePatternResolver.getResources("classpath:/catalog/domains/*.yaml");
            List<CatalogDomain> domains = java.util.Arrays.stream(resources)
                    .map(this::loadDomain)
                    .toList();
            return new OpsAgentCatalog(domains);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private CatalogDomain loadDomain(Resource resource) {
        try {
            Object loaded = yaml.load(resource.getInputStream());
            if (!(loaded instanceof Map<?, ?> map)) {
                throw new IllegalArgumentException("catalog domain must be a map: " + resource.getFilename());
            }
            return new CatalogDomain(
                    stringValue(map, "name"),
                    stringList(map, "labels"),
                    stringList(map, "synonyms")
            );
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private String stringValue(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (!(value instanceof String string) || string.isBlank()) {
            throw new IllegalArgumentException("catalog domain " + key + " is required");
        }
        return string;
    }

    private List<String> stringList(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (!(value instanceof List<?> list)) {
            return List.of();
        }
        return list.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .toList();
    }
}
