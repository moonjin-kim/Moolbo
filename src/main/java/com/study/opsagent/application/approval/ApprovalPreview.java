package com.study.opsagent.application.approval;

import com.study.opsagent.domain.llm.SqlParameterMetadata;
import java.util.List;

public record ApprovalPreview(
        String sql,
        List<SqlParameterMetadata> parameters,
        List<String> warnings
) {

    public ApprovalPreview {
        parameters = List.copyOf(parameters);
        warnings = List.copyOf(warnings);
    }
}
