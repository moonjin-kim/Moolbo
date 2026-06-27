package com.study.opsagent.infra.execution;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("ops-agent.analytics-db")
public record JdbcAnalyticsProperties(
        boolean enabled,
        String url,
        String username,
        String password,
        int maximumPoolSize
) {
}
