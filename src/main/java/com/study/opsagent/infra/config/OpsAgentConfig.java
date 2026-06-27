package com.study.opsagent.infra.config;

import com.study.opsagent.application.approval.ApprovalPreviewService;
import com.study.opsagent.application.context.ContextPackBuilder;
import com.study.opsagent.application.execution.QueryExecutor;
import com.study.opsagent.application.flow.OpsAgentQuestionFlowService;
import com.study.opsagent.application.llm.SqlCandidateGateway;
import com.study.opsagent.application.schema.SchemaSnapshotReader;
import com.study.opsagent.application.sql.SqlCandidateValidator;
import com.study.opsagent.domain.catalog.OpsAgentCatalog;
import com.study.opsagent.domain.catalog.OpsAgentCatalogPolicy;
import com.study.opsagent.infra.catalog.ResourceCatalogLoader;
import com.study.opsagent.infra.execution.FakeQueryExecutor;
import com.study.opsagent.infra.execution.JdbcAnalyticsProperties;
import com.study.opsagent.infra.execution.JdbcQueryExecutor;
import com.study.opsagent.infra.llm.FixtureSqlCandidateGateway;
import com.study.opsagent.infra.schema.ResourceSchemaSnapshotReader;
import java.util.HashSet;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.ResourcePatternResolver;

@Configuration
@EnableConfigurationProperties({OpsAgentProperties.class, JdbcAnalyticsProperties.class})
public class OpsAgentConfig {

    @Bean
    ResourceCatalogLoader resourceCatalogLoader(ResourcePatternResolver resourcePatternResolver) {
        return new ResourceCatalogLoader(resourcePatternResolver);
    }

    @Bean
    OpsAgentCatalog opsAgentCatalog(ResourceCatalogLoader catalogLoader) {
        return catalogLoader.load();
    }

    @Bean
    OpsAgentCatalogPolicy opsAgentCatalogPolicy() {
        return new OpsAgentCatalogPolicy();
    }

    @Bean
    SchemaSnapshotReader schemaSnapshotReader() {
        return new ResourceSchemaSnapshotReader(new ClassPathResource("schema/sample-commerce-schema.yaml"));
    }

    @Bean
    ContextPackBuilder contextPackBuilder(
            OpsAgentCatalog catalog,
            OpsAgentCatalogPolicy catalogPolicy,
            SchemaSnapshotReader schemaSnapshotReader
    ) {
        return new ContextPackBuilder(catalog, catalogPolicy, schemaSnapshotReader);
    }

    @Bean
    SqlCandidateGateway sqlCandidateGateway() {
        return new FixtureSqlCandidateGateway();
    }

    @Bean
    SqlCandidateValidator sqlCandidateValidator(OpsAgentCatalogPolicy catalogPolicy) {
        return new SqlCandidateValidator(catalogPolicy);
    }

    @Bean
    ApprovalPreviewService approvalPreviewService() {
        return new ApprovalPreviewService();
    }

    @Bean
    @ConditionalOnProperty(prefix = "ops-agent.analytics-db", name = "enabled", havingValue = "true")
    QueryExecutor jdbcQueryExecutor(JdbcAnalyticsProperties properties) {
        return new JdbcQueryExecutor(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    QueryExecutor queryExecutor() {
        return new FakeQueryExecutor();
    }

    @Bean
    OpsAgentQuestionFlowService opsAgentQuestionFlowService(
            OpsAgentProperties properties,
            ContextPackBuilder contextPackBuilder,
            SqlCandidateGateway sqlCandidateGateway,
            SqlCandidateValidator sqlCandidateValidator,
            ApprovalPreviewService approvalPreviewService,
            QueryExecutor queryExecutor
    ) {
        return new OpsAgentQuestionFlowService(
                new HashSet<>(properties.allowedRequesterIds()),
                properties.rowLimit(),
                contextPackBuilder,
                sqlCandidateGateway,
                sqlCandidateValidator,
                approvalPreviewService,
                queryExecutor
        );
    }
}
