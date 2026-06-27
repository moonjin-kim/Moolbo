package com.study.opsagent.application.flow;

import com.study.opsagent.application.approval.ApprovalPreview;
import com.study.opsagent.application.approval.ApprovalPreviewService;
import com.study.opsagent.application.context.ContextPack;
import com.study.opsagent.application.context.ContextPackBuilder;
import com.study.opsagent.application.execution.QueryExecutor;
import com.study.opsagent.application.llm.SqlCandidateGateway;
import com.study.opsagent.application.sql.SqlCandidateValidator;
import com.study.opsagent.application.sql.SqlSafetyModels.SqlValidationResult;
import com.study.opsagent.domain.llm.SqlCandidate;
import java.util.List;
import java.util.Set;

public class OpsAgentQuestionFlowService {

    private final Set<String> allowedRequesterIds;
    private final int rowLimit;
    private final ContextPackBuilder contextPackBuilder;
    private final SqlCandidateGateway sqlCandidateGateway;
    private final SqlCandidateValidator sqlCandidateValidator;
    private final ApprovalPreviewService approvalPreviewService;
    private final QueryExecutor queryExecutor;

    public OpsAgentQuestionFlowService(
            Set<String> allowedRequesterIds,
            int rowLimit,
            ContextPackBuilder contextPackBuilder,
            SqlCandidateGateway sqlCandidateGateway,
            SqlCandidateValidator sqlCandidateValidator,
            ApprovalPreviewService approvalPreviewService,
            QueryExecutor queryExecutor
    ) {
        this.allowedRequesterIds = Set.copyOf(allowedRequesterIds);
        this.rowLimit = rowLimit;
        this.contextPackBuilder = contextPackBuilder;
        this.sqlCandidateGateway = sqlCandidateGateway;
        this.sqlCandidateValidator = sqlCandidateValidator;
        this.approvalPreviewService = approvalPreviewService;
        this.queryExecutor = queryExecutor;
    }

    public QuestionResult answer(QuestionCommand command) {
        if (!allowedRequesterIds.contains(command.requesterId())) {
            return new QuestionResult("REJECTED", "허용되지 않은 요청자입니다.", null, null, List.of());
        }
        ContextPack contextPack = contextPackBuilder.build(command.question());
        SqlCandidate candidate = sqlCandidateGateway.generate(command.question(), contextPack);
        SqlValidationResult validationResult = sqlCandidateValidator.validate(candidate);
        if (!validationResult.valid()) {
            ApprovalPreview preview = approvalPreviewService.preview(candidate);
            return new QuestionResult("INVALID_SQL", validationResult.reason(), contextPack, preview, List.of());
        }
        ApprovalPreview preview = approvalPreviewService.preview(candidate);
        return new QuestionResult(
                "SUCCEEDED",
                "쿼리 실행이 완료되었습니다.",
                contextPack,
                preview,
                queryExecutor.execute(validationResult.executableSql().sql(), rowLimit)
        );
    }
}
