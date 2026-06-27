package com.study.opsagent.application.sql;

import com.study.opsagent.application.sql.SqlSafetyModels.ExecutableSql;
import com.study.opsagent.application.sql.SqlSafetyModels.SqlValidationResult;
import com.study.opsagent.application.sql.SqlSafetyModels.SqlValidationStatus;
import com.study.opsagent.domain.catalog.OpsAgentCatalogPolicy;
import com.study.opsagent.domain.llm.SqlCandidate;
import java.util.Locale;
import java.util.regex.Pattern;

public class SqlCandidateValidator {

    private static final Pattern FORBIDDEN_STATEMENT = Pattern.compile(
            "\\b(insert|update|delete|merge|create|alter|drop|truncate|grant|revoke|call|execute)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private final OpsAgentCatalogPolicy catalogPolicy;

    public SqlCandidateValidator(OpsAgentCatalogPolicy catalogPolicy) {
        this.catalogPolicy = catalogPolicy;
    }

    public SqlValidationResult validate(SqlCandidate candidate) {
        String sql = candidate.sql().strip();
        if (hasMultipleStatements(sql)) {
            return SqlValidationResult.invalid(SqlValidationStatus.MULTIPLE_STATEMENTS, "SQL은 단일 문장이어야 합니다.");
        }
        if (!startsWithReadOnlyStatement(sql) || FORBIDDEN_STATEMENT.matcher(sql).find()) {
            return SqlValidationResult.invalid(SqlValidationStatus.FORBIDDEN_STATEMENT, "읽기 전용 SELECT/CTE만 허용합니다.");
        }
        for (String blockedColumn : catalogPolicy.blockedColumns()) {
            if (containsIdentifier(sql, blockedColumn)) {
                return SqlValidationResult.invalid(SqlValidationStatus.BLOCKED_COLUMN, "차단 컬럼을 포함합니다: " + blockedColumn);
            }
        }
        return SqlValidationResult.valid(ExecutableSql.from(candidate));
    }

    private boolean startsWithReadOnlyStatement(String sql) {
        String normalized = sql.toLowerCase(Locale.ROOT);
        return normalized.startsWith("select ") || normalized.startsWith("with ");
    }

    private boolean hasMultipleStatements(String sql) {
        String withoutTrailingSemicolon = sql.endsWith(";")
                ? sql.substring(0, sql.length() - 1)
                : sql;
        return withoutTrailingSemicolon.contains(";");
    }

    private boolean containsIdentifier(String sql, String identifier) {
        return Pattern.compile("\\b" + Pattern.quote(identifier) + "\\b", Pattern.CASE_INSENSITIVE)
                .matcher(sql)
                .find();
    }
}
