package com.eduassess.submission.service;

import com.eduassess.submission.client.EvaluationServiceClient;
import com.eduassess.submission.client.ExamServiceClient;
import com.eduassess.submission.dto.*;
import com.eduassess.submission.model.Submission;
import com.eduassess.submission.model.SubmissionAnswer;
import com.eduassess.submission.model.SubmissionStatus;
import com.eduassess.submission.repository.SubmissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SubmissionService {

    private static final Logger log = LoggerFactory.getLogger(SubmissionService.class);

    private final SubmissionRepository submissionRepository;
    private final ExamServiceClient examServiceClient;
    private final EvaluationServiceClient evaluationServiceClient;

    public SubmissionService(SubmissionRepository submissionRepository,
                             ExamServiceClient examServiceClient,
                             EvaluationServiceClient evaluationServiceClient) {
        this.submissionRepository = submissionRepository;
        this.examServiceClient = examServiceClient;
        this.evaluationServiceClient = evaluationServiceClient;
    }

    public SubmissionDto startExam(StartExamRequest request) {
        // Fetch exam info
        ExamDetailDto exam;
        try {
            exam = examServiceClient.getExamById(request.getExamId());
        } catch (Exception e) {
            log.warn("Could not fetch exam via Feign client: {}", e.getMessage());
            exam = new ExamDetailDto();
            exam.setId(request.getExamId());
            exam.setTitle("Online Certification Exam");
            exam.setDurationMinutes(30);
            exam.setTotalMarks(10);
            exam.setPassingMarks(6);
        }

        Submission submission = new Submission();
        submission.setStudentId(request.getStudentId());
        submission.setStudentEmail(request.getStudentEmail());
        submission.setStudentName(request.getStudentName());
        submission.setExamId(request.getExamId());
        submission.setExamTitle(exam.getTitle());
        submission.setTotalMarks(exam.getTotalMarks());
        submission.setStartedAt(LocalDateTime.now());
        submission.setStatus(SubmissionStatus.IN_PROGRESS);

        Submission saved = submissionRepository.save(submission);
        return SubmissionDto.fromEntity(saved);
    }

    public SubmissionDto submitExam(SubmitExamRequest request) {
        Submission submission = submissionRepository.findById(request.getSubmissionId())
                .orElseThrow(() -> new IllegalArgumentException("Submission not found with ID: " + request.getSubmissionId()));

        if (submission.getStatus() == SubmissionStatus.EVALUATED || submission.getStatus() == SubmissionStatus.SUBMITTED) {
            return SubmissionDto.fromEntity(submission);
        }

        LocalDateTime now = LocalDateTime.now();
        long elapsedSeconds = Duration.between(submission.getStartedAt(), now).toSeconds();
        submission.setDurationSecondsTaken(elapsedSeconds);
        submission.setSubmittedAt(now);

        // Fetch exam to verify time bound
        int durationMinutes = 30; // default fallback
        try {
            ExamDetailDto exam = examServiceClient.getExamById(submission.getExamId());
            if (exam != null && exam.getDurationMinutes() != null) {
                durationMinutes = exam.getDurationMinutes();
            }
        } catch (Exception e) {
            log.warn("Failed to contact Exam Service for time validation: {}", e.getMessage());
        }

        // 2 minutes grace period for network latency
        long maxAllowedSeconds = (durationMinutes * 60L) + 120L;
        boolean expired = elapsedSeconds > maxAllowedSeconds;
        if (expired) {
            log.warn("Submission ID {} exceeded time limit: {}s > {}s", submission.getId(), elapsedSeconds, maxAllowedSeconds);
            submission.setStatus(SubmissionStatus.EXPIRED);
            submission.setScore(0);
            submission.setPercentage(0.0);
            submission.setPassed(false);
        } else {
            submission.setStatus(SubmissionStatus.SUBMITTED);
        }

        // Ingest answers
        if (request.getAnswers() != null) {
            for (AnswerItemDto ans : request.getAnswers()) {
                SubmissionAnswer answer = new SubmissionAnswer(ans.getQuestionId(), ans.getSelectedOption());
                submission.addAnswer(answer);
            }
        }

        Submission saved = submissionRepository.save(submission);

        if (expired) {
            return SubmissionDto.fromEntity(saved);
        }

        // Trigger Inter-Service Automated Evaluation
        try {
            EvaluationRequest evalRequest = new EvaluationRequest(
                    saved.getId(),
                    saved.getStudentId(),
                    saved.getStudentEmail(),
                    saved.getStudentName(),
                    saved.getExamId(),
                    request.getAnswers()
            );

            EvaluationResponse evalResponse = evaluationServiceClient.evaluateSubmission(evalRequest);

            saved.setScore(evalResponse.getScore());
            saved.setTotalMarks(evalResponse.getMaxScore());
            saved.setPercentage(evalResponse.getPercentage());
            saved.setPassed(evalResponse.getPassed());
            saved.setStatus(SubmissionStatus.EVALUATED);
            saved = submissionRepository.save(saved);

        } catch (Exception e) {
            log.error("Error during inter-service evaluation call for submission ID {}: {}", saved.getId(), e.getMessage());
        }

        return SubmissionDto.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public SubmissionDto getSubmissionById(Long id) {
        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found with ID: " + id));
        return SubmissionDto.fromEntity(submission);
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> getSubmissionsByStudent(Long studentId) {
        return submissionRepository.findByStudentIdOrderByStartedAtDesc(studentId).stream()
                .map(SubmissionDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> getSubmissionsByExam(Long examId) {
        return submissionRepository.findByExamIdOrderBySubmittedAtDesc(examId).stream()
                .map(SubmissionDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> getAllSubmissions() {
        return submissionRepository.findAll().stream()
                .map(SubmissionDto::fromEntity)
                .collect(Collectors.toList());
    }
}
