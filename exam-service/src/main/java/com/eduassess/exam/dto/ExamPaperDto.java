package com.eduassess.exam.dto;

import com.eduassess.exam.model.Exam;

import java.util.List;
import java.util.stream.Collectors;

public class ExamPaperDto {
    private Long id;
    private String title;
    private String description;
    private String category;
    private Integer durationMinutes;
    private Integer totalMarks;
    private Integer passingMarks;
    private List<SanitizedQuestionDto> questions;

    public ExamPaperDto() {}

    public static ExamPaperDto fromEntity(Exam exam) {
        ExamPaperDto dto = new ExamPaperDto();
        dto.setId(exam.getId());
        dto.setTitle(exam.getTitle());
        dto.setDescription(exam.getDescription());
        dto.setCategory(exam.getCategory());
        dto.setDurationMinutes(exam.getDurationMinutes());
        dto.setTotalMarks(exam.getTotalMarks());
        dto.setPassingMarks(exam.getPassingMarks());

        if (exam.getQuestions() != null) {
            dto.setQuestions(exam.getQuestions().stream()
                    .map(SanitizedQuestionDto::fromEntity)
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Integer getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(Integer totalMarks) {
        this.totalMarks = totalMarks;
    }

    public Integer getPassingMarks() {
        return passingMarks;
    }

    public void setPassingMarks(Integer passingMarks) {
        this.passingMarks = passingMarks;
    }

    public List<SanitizedQuestionDto> getQuestions() {
        return questions;
    }

    public void setQuestions(List<SanitizedQuestionDto> questions) {
        this.questions = questions;
    }
}
