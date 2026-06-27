package com.study.opsagent.domain.catalog;

import java.util.List;

public record CatalogDomain(
        String name,
        List<String> labels,
        List<String> synonyms
) {

    public CatalogDomain {
        labels = List.copyOf(labels);
        synonyms = List.copyOf(synonyms);
    }

    public boolean matches(String question) {
        return question.contains(name)
                || labels.stream().anyMatch(question::contains)
                || synonyms.stream().anyMatch(question::contains);
    }
}
