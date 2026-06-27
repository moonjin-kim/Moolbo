package com.study.opsagent.application.execution;

import com.study.opsagent.domain.execution.QueryRow;
import java.util.List;

public interface QueryExecutor {

    List<QueryRow> execute(String sql, int rowLimit);
}
