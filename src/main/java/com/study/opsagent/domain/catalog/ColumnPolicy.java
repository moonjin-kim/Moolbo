package com.study.opsagent.domain.catalog;

public enum ColumnPolicy {
    ALLOWED_DIMENSION,
    ALLOWED_METRIC,
    AGGREGATE_ONLY,
    MASKED,
    BLOCKED,
    UNCLASSIFIED
}
