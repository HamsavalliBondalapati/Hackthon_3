package com.eduassess.submission.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public class SubmitExamRequest {

    @NotNull(message = "Submission ID is required")
    private Long submissionId;

    private List<AnswerItemDto> answers;

    public SubmitExamRequest() {}

    public SubmitExamRequest(Long submissionId, List<AnswerItemDto> answers) {
        this.submissionId = submissionId;
        this.answers = answers;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public List<AnswerItemDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerItemDto> answers) {
        this.answers = answers;
    }
}
