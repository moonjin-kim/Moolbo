package com.study.opsagent.domain.catalog;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

public record OpsAgentCatalog(
        String hash,
        List<CatalogDomain> domains
) {

    public OpsAgentCatalog(List<CatalogDomain> domains) {
        this(hash(domains), domains);
    }

    public OpsAgentCatalog {
        domains = List.copyOf(domains);
    }

    private static String hash(List<CatalogDomain> domains) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (CatalogDomain domain : domains) {
                digest.update(domain.name().getBytes(StandardCharsets.UTF_8));
                digest.update((byte) 0);
                domain.labels().forEach(label -> digest.update(label.getBytes(StandardCharsets.UTF_8)));
                domain.synonyms().forEach(synonym -> digest.update(synonym.getBytes(StandardCharsets.UTF_8)));
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
