package com.study.opsagent.domain.catalog;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.yaml.snakeyaml.Yaml;

public class OpsAgentCatalogPolicy {

    private static final String POLICY_PATH = "catalog/policies/column-policies.yaml";

    private final Map<String, ColumnPolicy> policies;

    public OpsAgentCatalogPolicy() {
        this.policies = loadPolicies();
    }

    public ColumnPolicy classify(String columnName) {
        return policies.getOrDefault(columnName, ColumnPolicy.UNCLASSIFIED);
    }

    public boolean canExposeRaw(String columnName) {
        return classify(columnName) == ColumnPolicy.ALLOWED_DIMENSION;
    }

    public boolean canUseInSql(String columnName) {
        ColumnPolicy policy = classify(columnName);
        return policy == ColumnPolicy.ALLOWED_DIMENSION
                || policy == ColumnPolicy.ALLOWED_METRIC
                || policy == ColumnPolicy.AGGREGATE_ONLY
                || policy == ColumnPolicy.MASKED;
    }

    public List<String> blockedColumns() {
        return policies.entrySet().stream()
                .filter(entry -> entry.getValue() == ColumnPolicy.BLOCKED)
                .map(Map.Entry::getKey)
                .toList();
    }

    private Map<String, ColumnPolicy> loadPolicies() {
        try {
            Object loaded = new Yaml().load(new ClassPathResource(POLICY_PATH).getInputStream());
            if (!(loaded instanceof Map<?, ?> map)) {
                throw new IllegalArgumentException("column policy file must be a map");
            }
            Map<String, ColumnPolicy> result = new HashMap<>();
            Map<ColumnPolicy, String> keys = new EnumMap<>(ColumnPolicy.class);
            keys.put(ColumnPolicy.ALLOWED_DIMENSION, "allowed_dimension");
            keys.put(ColumnPolicy.ALLOWED_METRIC, "allowed_metric");
            keys.put(ColumnPolicy.AGGREGATE_ONLY, "aggregate_only");
            keys.put(ColumnPolicy.MASKED, "masked");
            keys.put(ColumnPolicy.BLOCKED, "blocked");
            keys.forEach((policy, key) -> putAll(result, map, key, policy));
            return Map.copyOf(result);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private void putAll(
            Map<String, ColumnPolicy> result,
            Map<?, ?> map,
            String key,
            ColumnPolicy policy
    ) {
        Object value = map.get(key);
        if (value == null) {
            return;
        }
        if (!(value instanceof List<?> columns)) {
            throw new IllegalArgumentException("column policy " + key + " must be a list");
        }
        for (Object column : columns) {
            if (!(column instanceof String columnName) || columnName.isBlank()) {
                throw new IllegalArgumentException("column policy " + key + " must contain strings");
            }
            ColumnPolicy previous = result.put(columnName, policy);
            if (previous != null) {
                throw new IllegalArgumentException("duplicated column policy: " + columnName);
            }
        }
    }
}
