package com.study.opsagent.application.sql;

import static org.assertj.core.api.Assertions.assertThat;

import com.study.opsagent.application.sql.SqlSafetyModels.SqlValidationStatus;
import com.study.opsagent.domain.catalog.OpsAgentCatalogPolicy;
import com.study.opsagent.domain.llm.SqlCandidate;
import org.junit.jupiter.api.Test;

class SqlCandidateValidatorTest {

    private final SqlCandidateValidator validator = new SqlCandidateValidator(new OpsAgentCatalogPolicy());

    @Test
    void select와_cte는_허용한다() {
        assertThat(validator.validate(SqlCandidate.of("SELECT status, COUNT(*) FROM orders GROUP BY status")).status())
                .isEqualTo(SqlValidationStatus.VALID);
        assertThat(validator.validate(SqlCandidate.of("""
                WITH daily_orders AS (
                    SELECT ordered_at, order_id FROM orders
                )
                SELECT ordered_at, COUNT(*) FROM daily_orders GROUP BY ordered_at
                """)).status()).isEqualTo(SqlValidationStatus.VALID);
    }

    @Test
    void 쓰기_문장과_다중_문장을_거부한다() {
        assertThat(validator.validate(SqlCandidate.of("DELETE FROM orders")).status())
                .isEqualTo(SqlValidationStatus.FORBIDDEN_STATEMENT);
        assertThat(validator.validate(SqlCandidate.of("SELECT * FROM orders; SELECT * FROM customers")).status())
                .isEqualTo(SqlValidationStatus.MULTIPLE_STATEMENTS);
    }

    @Test
    void 차단_컬럼을_포함하면_거부한다() {
        assertThat(validator.validate(SqlCandidate.of("SELECT private_note FROM customers")).status())
                .isEqualTo(SqlValidationStatus.BLOCKED_COLUMN);
    }
}
