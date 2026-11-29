package com.eduassess.submission.dto;

import java.util.List;

public class EvaluationRequest {

    private Long submissionId;
    private Long studentId;
    private String studentEmail;
    private String studentName;
    private Long examId;
    private List<AnswerItemDto> answers;

    public EvaluationRequest() {}

    public EvaluationRequest(Long submissionId, Long studentId, String studentEmail, String studentName, Long examId, List<AnswerItemDto> answers) {
        this.submissionId = submissionId;
        this.studentId = studentId;
        this.studentEmail = studentEmail;
        this.studentName = studentName;
        this.examId = examId;
        this.answers = answers;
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

    public List<AnswerItemDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerItemDto> answers) {
        this.answers = answers;
    }
}
