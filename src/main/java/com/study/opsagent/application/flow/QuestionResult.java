package com.study.opsagent.application.flow;

import com.study.opsagent.application.approval.ApprovalPreview;
import com.study.opsagent.application.context.ContextPack;
import com.study.opsagent.domain.execution.QueryRow;
import java.util.List;

public record QuestionResult(
        String status,
        String message,
        ContextPack contextPack,
        ApprovalPreview approvalPreview,
        List<QueryRow> rows
) {

    public QuestionResult {
        rows = List.copyOf(rows);
    }
}
