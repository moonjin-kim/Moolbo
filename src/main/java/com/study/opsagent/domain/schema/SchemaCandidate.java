package com.study.opsagent.domain.schema;

import java.util.List;

public record SchemaCandidate(
        SchemaTable table,
        List<SchemaColumn> columns
) {

    public SchemaCandidate {
        columns = List.copyOf(columns);
    }
}
