package com.study.opsagent.application.context;

import com.study.opsagent.domain.schema.SchemaCandidate;
import java.util.List;

public record ContextPack(
        String catalogHash,
        String schemaHash,
        List<ContextPackDomain> domains,
        List<SchemaCandidate> schemaCandidates
) {

    public ContextPack {
        domains = List.copyOf(domains);
        schemaCandidates = List.copyOf(schemaCandidates);
    }
}
