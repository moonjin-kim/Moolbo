package com.study.opsagent.application.context;

import com.study.opsagent.domain.catalog.CatalogDomain;
import java.util.List;

public record ContextPackDomain(
        String name,
        List<String> labels,
        List<String> synonyms
) {

    public ContextPackDomain {
        labels = List.copyOf(labels);
        synonyms = List.copyOf(synonyms);
    }

    public static ContextPackDomain from(CatalogDomain domain) {
        return new ContextPackDomain(domain.name(), domain.labels(), domain.synonyms());
    }
}
