package com.study.opsagent.application.approval;

import com.study.opsagent.domain.llm.SqlCandidate;
import java.util.ArrayList;
import java.util.List;

public class ApprovalPreviewService {

    public ApprovalPreview preview(SqlCandidate candidate) {
        List<String> warnings = new ArrayList<>();
        if (!candidate.sql().toLowerCase().contains(" limit ")) {
            warnings.add("LIMIT 절이 없어 row-limit 설정이 적용됩니다.");
        }
        return new ApprovalPreview(candidate.sql(), candidate.parameters(), warnings);
    }
}
