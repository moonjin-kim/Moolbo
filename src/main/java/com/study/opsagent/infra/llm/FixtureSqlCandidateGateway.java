package com.study.opsagent.infra.llm;

import com.study.opsagent.application.context.ContextPack;
import com.study.opsagent.application.llm.SqlCandidateGateway;
import com.study.opsagent.domain.llm.SqlCandidate;
import java.util.Locale;

public class FixtureSqlCandidateGateway implements SqlCandidateGateway {

    @Override
    public SqlCandidate generate(String question, ContextPack contextPack) {
        String normalized = question.toLowerCase(Locale.ROOT);
        if (normalized.contains("고객") || normalized.contains("customer")) {
            return SqlCandidate.of("""
                    SELECT created_at, COUNT(*) AS customer_count
                    FROM customers
                    GROUP BY created_at
                    ORDER BY created_at DESC
                    LIMIT 100
                    """);
        }
        if (normalized.contains("상품") || normalized.contains("product")) {
            return SqlCandidate.of("""
                    SELECT category, COUNT(*) AS product_count
                    FROM products
                    GROUP BY category
                    ORDER BY product_count DESC
                    LIMIT 100
                    """);
        }
        return SqlCandidate.of("""
                SELECT status, COUNT(*) AS order_count, SUM(net_amount) AS net_amount
                FROM orders
                GROUP BY status
                ORDER BY order_count DESC
                LIMIT 100
                """);
    }
}
