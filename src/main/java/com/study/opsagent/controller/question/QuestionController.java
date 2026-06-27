package com.study.opsagent.controller.question;

import com.study.opsagent.application.flow.OpsAgentQuestionFlowService;
import com.study.opsagent.application.flow.QuestionCommand;
import com.study.opsagent.application.flow.QuestionResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final OpsAgentQuestionFlowService questionFlowService;

    public QuestionController(OpsAgentQuestionFlowService questionFlowService) {
        this.questionFlowService = questionFlowService;
    }

    @PostMapping
    public QuestionResult answer(@Valid @RequestBody QuestionRequest request) {
        return questionFlowService.answer(new QuestionCommand(request.requesterId(), request.question()));
    }

    public record QuestionRequest(
            @NotBlank String requesterId,
            @NotBlank String question
    ) {
    }
}
