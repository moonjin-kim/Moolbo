package com.study.opsagent.application.llm;

import com.study.opsagent.application.context.ContextPack;
import com.study.opsagent.domain.llm.SqlCandidate;

public interface SqlCandidateGateway {

    SqlCandidate generate(String question, ContextPack contextPack);
}
