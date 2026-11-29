package com.eduassess.submission.dto;

import jakarta.validation.constraints.NotNull;

public class StartExamRequest {

    @NotNull(message = "Exam ID is required")
    private Long examId;

    private Long studentId;
    private String studentEmail;
    private String studentName;

    public StartExamRequest() {}

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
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
}
