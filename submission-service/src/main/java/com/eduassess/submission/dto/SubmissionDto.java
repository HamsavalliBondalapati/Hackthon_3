package com.eduassess.submission.dto;

import com.eduassess.submission.model.Submission;
import com.eduassess.submission.model.SubmissionStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class SubmissionDto {

    private Long id;
    private Long studentId;
    private String studentEmail;
    private String studentName;
    private Long examId;
    private String examTitle;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private Long durationSecondsTaken;
    private SubmissionStatus status;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private Boolean passed;
    private List<AnswerItemDto> answers;

    public SubmissionDto() {}

    public static SubmissionDto fromEntity(Submission s) {
        SubmissionDto dto = new SubmissionDto();
        dto.setId(s.getId());
        dto.setStudentId(s.getStudentId());
        dto.setStudentEmail(s.getStudentEmail());
        dto.setStudentName(s.getStudentName());
        dto.setExamId(s.getExamId());
        dto.setExamTitle(s.getExamTitle());
        dto.setStartedAt(s.getStartedAt());
        dto.setSubmittedAt(s.getSubmittedAt());
        dto.setDurationSecondsTaken(s.getDurationSecondsTaken());
        dto.setStatus(s.getStatus());
        dto.setScore(s.getScore());
        dto.setTotalMarks(s.getTotalMarks());
        dto.setPercentage(s.getPercentage());
        dto.setPassed(s.getPassed());

        if (s.getAnswers() != null) {
            dto.setAnswers(s.getAnswers().stream()
                    .map(a -> new AnswerItemDto(a.getQuestionId(), a.getSelectedOption()))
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

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Long getDurationSecondsTaken() {
        return durationSecondsTaken;
    }

    public void setDurationSecondsTaken(Long durationSecondsTaken) {
        this.durationSecondsTaken = durationSecondsTaken;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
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

    public List<AnswerItemDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerItemDto> answers) {
        this.answers = answers;
    }
}
