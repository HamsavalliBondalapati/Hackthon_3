package com.eduassess.evaluation.dto;

import com.eduassess.evaluation.model.QuestionEvaluation;

public class QuestionEvaluationDto {

    private Long questionId;
    private String questionText;
    private String selectedOption;
    private String correctOption;
    private Boolean isCorrect;
    private Integer marksAwarded;
    private Integer maxMarks;
    private String explanation;

    public QuestionEvaluationDto() {}

    public static QuestionEvaluationDto fromEntity(QuestionEvaluation qe) {
        QuestionEvaluationDto dto = new QuestionEvaluationDto();
        dto.setQuestionId(qe.getQuestionId());
        dto.setQuestionText(qe.getQuestionText());
        dto.setSelectedOption(qe.getSelectedOption());
        dto.setCorrectOption(qe.getCorrectOption());
        dto.setIsCorrect(qe.getIsCorrect());
        dto.setMarksAwarded(qe.getMarksAwarded());
        dto.setMaxMarks(qe.getMaxMarks());
        dto.setExplanation(qe.getExplanation());
        return dto;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public String getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(String correctOption) {
        this.correctOption = correctOption;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean correct) {
        isCorrect = correct;
    }

    public Integer getMarksAwarded() {
        return marksAwarded;
    }

    public void setMarksAwarded(Integer marksAwarded) {
        this.marksAwarded = marksAwarded;
    }

    public Integer getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(Integer maxMarks) {
        this.maxMarks = maxMarks;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
