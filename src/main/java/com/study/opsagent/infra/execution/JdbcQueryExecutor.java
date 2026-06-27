package com.study.opsagent.infra.execution;

import com.study.opsagent.application.execution.QueryExecutor;
import com.study.opsagent.domain.execution.QueryRow;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;

public class JdbcQueryExecutor implements QueryExecutor, AutoCloseable {

    private final HikariDataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public JdbcQueryExecutor(JdbcAnalyticsProperties properties) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(properties.url());
        config.setUsername(properties.username());
        config.setPassword(properties.password());
        config.setMaximumPoolSize(Math.max(properties.maximumPoolSize(), 1));
        this.dataSource = new HikariDataSource(config);
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public List<QueryRow> execute(String sql, int rowLimit) {
        String limitedSql = sql.toLowerCase().contains(" limit ")
                ? sql
                : sql + " LIMIT " + rowLimit;
        return jdbcTemplate.queryForList(limitedSql).stream()
                .limit(rowLimit)
                .map(QueryRow::new)
                .toList();
    }

    @Override
    public void close() {
        dataSource.close();
    }
}
