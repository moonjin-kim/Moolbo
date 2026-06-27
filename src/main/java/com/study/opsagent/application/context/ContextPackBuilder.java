package com.study.opsagent.application.context;

import com.study.opsagent.application.schema.SchemaSnapshotReader;
import com.study.opsagent.domain.catalog.OpsAgentCatalog;
import com.study.opsagent.domain.catalog.OpsAgentCatalogPolicy;
import com.study.opsagent.domain.schema.SchemaCandidate;
import com.study.opsagent.domain.schema.SchemaColumn;
import com.study.opsagent.domain.schema.SchemaSnapshot;
import java.util.List;

public class ContextPackBuilder {

    private final OpsAgentCatalog catalog;
    private final OpsAgentCatalogPolicy catalogPolicy;
    private final SchemaSnapshotReader schemaSnapshotReader;

    public ContextPackBuilder(
            OpsAgentCatalog catalog,
            OpsAgentCatalogPolicy catalogPolicy,
            SchemaSnapshotReader schemaSnapshotReader
    ) {
        this.catalog = catalog;
        this.catalogPolicy = catalogPolicy;
        this.schemaSnapshotReader = schemaSnapshotReader;
    }

    public ContextPack build(String question) {
        SchemaSnapshot schemaSnapshot = schemaSnapshotReader.read();
        List<ContextPackDomain> domains = catalog.domains().stream()
                .filter(domain -> domain.matches(question))
                .map(ContextPackDomain::from)
                .toList();
        List<SchemaCandidate> schemaCandidates = schemaSnapshot.findCandidates(question).stream()
                .map(this::allowedCandidate)
                .filter(candidate -> !candidate.columns().isEmpty())
                .toList();
        return new ContextPack(catalog.hash(), schemaSnapshot.hash(), domains, schemaCandidates);
    }

    private SchemaCandidate allowedCandidate(SchemaCandidate candidate) {
        List<SchemaColumn> columns = candidate.columns().stream()
                .filter(column -> catalogPolicy.canUseInSql(column.name()))
                .toList();
        return new SchemaCandidate(candidate.table(), columns);
    }
}
