package com.study.opsagent.application.context;

import static org.assertj.core.api.Assertions.assertThat;

import com.study.opsagent.domain.catalog.CatalogDomain;
import com.study.opsagent.domain.catalog.OpsAgentCatalog;
import com.study.opsagent.domain.catalog.OpsAgentCatalogPolicy;
import com.study.opsagent.domain.schema.SchemaColumn;
import com.study.opsagent.domain.schema.SchemaSnapshot;
import com.study.opsagent.domain.schema.SchemaTable;
import java.util.List;
import org.junit.jupiter.api.Test;

class ContextPackBuilderTest {

    @Test
    void 질문과_관련된_도메인과_허용된_스키마_컬럼을_선별한다() {
        ContextPackBuilder builder = new ContextPackBuilder(
                new OpsAgentCatalog(List.of(new CatalogDomain("주문", List.of("주문"), List.of("order")))),
                new OpsAgentCatalogPolicy(),
                () -> new SchemaSnapshot(List.of(new SchemaTable(
                        "orders",
                        "주문 헤더",
                        List.of(
                                new SchemaColumn("order_id", "주문 식별자"),
                                new SchemaColumn("net_amount", "주문 금액"),
                                new SchemaColumn("private_note", "차단 컬럼")
                        )
                )))
        );

        ContextPack contextPack = builder.build("주문 금액을 보여줘");

        assertThat(contextPack.domains()).extracting(ContextPackDomain::name).containsExactly("주문");
        assertThat(contextPack.schemaCandidates()).hasSize(1);
        assertThat(contextPack.schemaCandidates().getFirst().columns())
                .extracting(SchemaColumn::name)
                .contains("order_id", "net_amount")
                .doesNotContain("private_note");
    }
}
