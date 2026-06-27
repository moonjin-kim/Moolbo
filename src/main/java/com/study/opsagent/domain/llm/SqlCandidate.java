package com.study.opsagent.domain.llm;

import java.util.List;

public record SqlCandidate(
        String sql,
        List<SqlParameterMetadata> parameters
) {

    public SqlCandidate {
        parameters = List.copyOf(parameters);
    }

    public static SqlCandidate of(String sql) {
        return new SqlCandidate(sql, List.of());
    }
}
