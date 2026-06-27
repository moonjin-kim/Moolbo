package com.study.opsagent.domain.schema;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

public record SchemaSnapshot(
        String hash,
        List<SchemaTable> tables
) {

    public SchemaSnapshot(List<SchemaTable> tables) {
        this(hash(tables), tables);
    }

    public SchemaSnapshot {
        tables = List.copyOf(tables);
    }

    public List<SchemaCandidate> findCandidates(String question) {
        return tables.stream()
                .map(table -> new SchemaCandidate(table, table.matchingColumns(question)))
                .filter(candidate -> !candidate.columns().isEmpty())
                .toList();
    }

    private static String hash(List<SchemaTable> tables) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (SchemaTable table : tables) {
                digest.update(table.name().getBytes(StandardCharsets.UTF_8));
                table.columns().forEach(column -> digest.update(column.name().getBytes(StandardCharsets.UTF_8)));
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
