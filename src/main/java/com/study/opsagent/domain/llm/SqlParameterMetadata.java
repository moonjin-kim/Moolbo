package com.study.opsagent.domain.llm;

public record SqlParameterMetadata(
        String name,
        String type,
        String label,
        String description,
        boolean required
) {
}
