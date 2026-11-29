package com.eduassess.evaluation.dto;

import com.eduassess.evaluation.model.EvaluationResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class EvaluationResultDto {

    private Long id;
    private Long submissionId;
    private Long studentId;
    private String studentEmail;
    private String studentName;
    private Long examId;
    private String examTitle;
    private Integer score;
    private Integer maxScore;
    private Integer passingMarks;
    private Double percentage;
    private Boolean passed;
    private LocalDateTime evaluatedAt;
    private List<QuestionEvaluationDto> questionEvaluations;

    public EvaluationResultDto() {}

    public static EvaluationResultDto fromEntity(EvaluationResult result) {
        EvaluationResultDto dto = new EvaluationResultDto();
        dto.setId(result.getId());
        dto.setSubmissionId(result.getSubmissionId());
        dto.setStudentId(result.getStudentId());
        dto.setStudentEmail(result.getStudentEmail());
        dto.setStudentName(result.getStudentName());
        dto.setExamId(result.getExamId());
        dto.setExamTitle(result.getExamTitle());
        dto.setScore(result.getScore());
        dto.setMaxScore(result.getMaxScore());
        dto.setPassingMarks(result.getPassingMarks());
        dto.setPercentage(result.getPercentage());
        dto.setPassed(result.getPassed());
        dto.setEvaluatedAt(result.getEvaluatedAt());

        if (result.getQuestionEvaluations() != null) {
            dto.setQuestionEvaluations(result.getQuestionEvaluations().stream()
                    .map(QuestionEvaluationDto::fromEntity)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(Integer maxScore) {
        this.maxScore = maxScore;
    }

    public Integer getPassingMarks() {
        return passingMarks;
    }

    public void setPassingMarks(Integer passingMarks) {
        this.passingMarks = passingMarks;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }

    public Boolean getPassed() {
        return passed;
    }

    public void setPassed(Boolean passed) {
        this.passed = passed;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }

    public List<QuestionEvaluationDto> getQuestionEvaluations() {
        return questionEvaluations;
    }

    public void setQuestionEvaluations(List<QuestionEvaluationDto> questionEvaluations) {
        this.questionEvaluations = questionEvaluations;
    }
}
