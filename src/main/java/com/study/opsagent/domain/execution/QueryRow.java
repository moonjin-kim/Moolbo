package com.study.opsagent.domain.execution;

import java.util.Map;

public record QueryRow(
        Map<String, Object> values
) {

    public QueryRow {
        values = Map.copyOf(values);
    }
}
