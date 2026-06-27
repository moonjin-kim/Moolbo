package com.study.opsagent.infra.config;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ops-agent")
public record OpsAgentProperties(
        List<String> allowedRequesterIds,
        Duration queryTimeout,
        int rowLimit
) {

    public OpsAgentProperties {
        allowedRequesterIds = allowedRequesterIds == null ? List.of() : List.copyOf(allowedRequesterIds);
        queryTimeout = queryTimeout == null ? Duration.ofSeconds(30) : queryTimeout;
        rowLimit = rowLimit <= 0 ? 100 : rowLimit;
    }
}
