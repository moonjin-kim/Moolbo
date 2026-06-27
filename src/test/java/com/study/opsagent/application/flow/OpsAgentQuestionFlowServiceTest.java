package com.study.opsagent.application.flow;

import static org.assertj.core.api.Assertions.assertThat;

import com.study.opsagent.application.approval.ApprovalPreviewService;
import com.study.opsagent.application.context.ContextPackBuilder;
import com.study.opsagent.application.sql.SqlCandidateValidator;
import com.study.opsagent.domain.catalog.CatalogDomain;
import com.study.opsagent.domain.catalog.OpsAgentCatalog;
import com.study.opsagent.domain.catalog.OpsAgentCatalogPolicy;
import com.study.opsagent.domain.schema.SchemaColumn;
import com.study.opsagent.domain.schema.SchemaSnapshot;
import com.study.opsagent.domain.schema.SchemaTable;
import com.study.opsagent.infra.execution.FakeQueryExecutor;
import com.study.opsagent.infra.llm.FixtureSqlCandidateGateway;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OpsAgentQuestionFlowServiceTest {

    @Test
    void 허용된_요청자의_질문을_SQL_후보로_검증하고_실행한다() {
        OpsAgentQuestionFlowService service = new OpsAgentQuestionFlowService(
                Set.of("study-user"),
                100,
                contextPackBuilder(),
                new FixtureSqlCandidateGateway(),
                new SqlCandidateValidator(new OpsAgentCatalogPolicy()),
                new ApprovalPreviewService(),
                new FakeQueryExecutor()
        );

        QuestionResult result = service.answer(new QuestionCommand("study-user", "최근 주문 건수 보여줘"));

        assertThat(result.status()).isEqualTo("SUCCEEDED");
        assertThat(result.approvalPreview().sql()).contains("FROM orders");
        assertThat(result.rows()).isNotEmpty();
    }

    @Test
    void 허용되지_않은_요청자는_거부한다() {
        OpsAgentQuestionFlowService service = new OpsAgentQuestionFlowService(
                Set.of("study-user"),
                100,
                contextPackBuilder(),
                new FixtureSqlCandidateGateway(),
                new SqlCandidateValidator(new OpsAgentCatalogPolicy()),
                new ApprovalPreviewService(),
                new FakeQueryExecutor()
        );

        QuestionResult result = service.answer(new QuestionCommand("unknown", "주문 보여줘"));

        assertThat(result.status()).isEqualTo("REJECTED");
    }

    private ContextPackBuilder contextPackBuilder() {
        return new ContextPackBuilder(
                new OpsAgentCatalog(List.of(new CatalogDomain("주문", List.of("주문"), List.of("order")))),
                new OpsAgentCatalogPolicy(),
                () -> new SchemaSnapshot(List.of(new SchemaTable(
                        "orders",
                        "주문 헤더",
                        List.of(
                                new SchemaColumn("status", "주문 상태"),
                                new SchemaColumn("order_count", "주문 수"),
                                new SchemaColumn("net_amount", "주문 금액")
                        )
                )))
        );
    }
}
