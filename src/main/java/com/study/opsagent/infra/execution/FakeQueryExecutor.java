package com.study.opsagent.infra.execution;

import com.study.opsagent.application.execution.QueryExecutor;
import com.study.opsagent.domain.execution.QueryRow;
import java.util.List;
import java.util.Map;

public class FakeQueryExecutor implements QueryExecutor {

    @Override
    public List<QueryRow> execute(String sql, int rowLimit) {
        return List.of(
                new QueryRow(Map.of("status", "PAID", "order_count", 12, "net_amount", 320000)),
                new QueryRow(Map.of("status", "READY", "order_count", 4, "net_amount", 85000))
        );
    }
}
