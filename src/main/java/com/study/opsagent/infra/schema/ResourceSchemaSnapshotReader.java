package com.study.opsagent.infra.schema;

import com.study.opsagent.application.schema.SchemaSnapshotReader;
import com.study.opsagent.domain.schema.SchemaColumn;
import com.study.opsagent.domain.schema.SchemaSnapshot;
import com.study.opsagent.domain.schema.SchemaTable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.Resource;
import org.yaml.snakeyaml.Yaml;

public class ResourceSchemaSnapshotReader implements SchemaSnapshotReader {

    private final Resource resource;
    private final Yaml yaml = new Yaml();

    public ResourceSchemaSnapshotReader(Resource resource) {
        this.resource = resource;
    }

    @Override
    public SchemaSnapshot read() {
        try {
            Object loaded = yaml.load(resource.getInputStream());
            if (!(loaded instanceof Map<?, ?> map)) {
                throw new IllegalArgumentException("schema snapshot resource must be a map");
            }
            return new SchemaSnapshot(tables(map));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private List<SchemaTable> tables(Map<?, ?> map) {
        Object value = map.get("tables");
        if (!(value instanceof List<?> tables)) {
            throw new IllegalArgumentException("schema snapshot tables must be a list");
        }
        return tables.stream()
                .map(this::table)
                .toList();
    }

    private SchemaTable table(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("schema snapshot table must be a map");
        }
        return new SchemaTable(
                stringValue(map, "name"),
                stringValue(map, "description"),
                columns(map)
        );
    }

    private List<SchemaColumn> columns(Map<?, ?> map) {
        Object value = map.get("columns");
        if (!(value instanceof List<?> columns)) {
            throw new IllegalArgumentException("schema snapshot columns must be a list");
        }
        return columns.stream()
                .map(this::column)
                .toList();
    }

    private SchemaColumn column(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("schema snapshot column must be a map");
        }
        return new SchemaColumn(stringValue(map, "name"), stringValue(map, "description"));
    }

    private String stringValue(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (!(value instanceof String string) || string.isBlank()) {
            throw new IllegalArgumentException("schema snapshot " + key + " is required");
        }
        return string;
    }
}
