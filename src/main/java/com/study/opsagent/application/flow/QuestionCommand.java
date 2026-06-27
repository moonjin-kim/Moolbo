package com.study.opsagent.application.flow;

public record QuestionCommand(
        String requesterId,
        String question
) {
}
