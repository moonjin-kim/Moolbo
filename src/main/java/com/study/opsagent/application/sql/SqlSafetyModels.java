package com.study.opsagent.application.sql;

import com.study.opsagent.domain.llm.SqlCandidate;

public final class SqlSafetyModels {

    private SqlSafetyModels() {
    }

    public enum SqlValidationStatus {
        VALID,
        MULTIPLE_STATEMENTS,
        FORBIDDEN_STATEMENT,
        BLOCKED_COLUMN
    }

    public record ExecutableSql(
            String sql
    ) {

        public static ExecutableSql from(SqlCandidate candidate) {
            return new ExecutableSql(candidate.sql());
        }
    }

    public record SqlValidationResult(
            SqlValidationStatus status,
            ExecutableSql executableSql,
            String reason
    ) {

        public static SqlValidationResult valid(ExecutableSql executableSql) {
            return new SqlValidationResult(SqlValidationStatus.VALID, executableSql, "");
        }

        public static SqlValidationResult invalid(SqlValidationStatus status, String reason) {
            return new SqlValidationResult(status, null, reason);
        }

        public boolean valid() {
            return status == SqlValidationStatus.VALID;
        }
    }
}
