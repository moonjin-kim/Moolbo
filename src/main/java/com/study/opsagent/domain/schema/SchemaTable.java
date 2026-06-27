package com.study.opsagent.domain.schema;

import java.util.List;
import java.util.Locale;

public record SchemaTable(
        String name,
        String description,
        List<SchemaColumn> columns
) {

    public SchemaTable {
        columns = List.copyOf(columns);
    }

    public List<SchemaColumn> matchingColumns(String question) {
        String normalizedQuestion = question.toLowerCase(Locale.ROOT);
        boolean tableMatched = containsToken(normalizedQuestion, name)
                || containsToken(normalizedQuestion, description);
        if (tableMatched) {
            return columns;
        }
        return columns.stream()
                .filter(column -> containsToken(normalizedQuestion, column.name())
                        || containsToken(normalizedQuestion, column.description()))
                .toList();
    }

    private boolean containsToken(String question, String value) {
        String normalized = value.toLowerCase(Locale.ROOT).replace('_', ' ');
        if (question.contains(normalized)) {
            return true;
        }
        for (String token : normalized.split("\\s+")) {
            if (!token.isBlank() && question.contains(token)) {
                return true;
            }
        }
        return false;
    }
}
