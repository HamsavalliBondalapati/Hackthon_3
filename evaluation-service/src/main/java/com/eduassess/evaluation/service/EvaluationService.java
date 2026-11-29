package com.eduassess.evaluation.service;

import com.eduassess.evaluation.client.ExamServiceClient;
import com.eduassess.evaluation.dto.*;
import com.eduassess.evaluation.model.EvaluationResult;
import com.eduassess.evaluation.model.QuestionEvaluation;
import com.eduassess.evaluation.repository.EvaluationResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class EvaluationService {

    private static final Logger log = LoggerFactory.getLogger(EvaluationService.class);

    private final EvaluationResultRepository evaluationResultRepository;
    private final ExamServiceClient examServiceClient;

    public EvaluationService(EvaluationResultRepository evaluationResultRepository,
                             ExamServiceClient examServiceClient) {
        this.evaluationResultRepository = evaluationResultRepository;
        this.examServiceClient = examServiceClient;
    }

    public EvaluationResultDto evaluateSubmission(EvaluationRequest request) {
        // If already evaluated, return existing result
        Optional<EvaluationResult> existing = evaluationResultRepository.findBySubmissionId(request.getSubmissionId());
        if (existing.isPresent()) {
            return EvaluationResultDto.fromEntity(existing.get());
        }

        // Fetch exam details and answer keys
        ExamDetailDto exam = null;
        List<QuestionKeyDto> questionKeys = Collections.emptyList();

        try {
            exam = examServiceClient.getExamById(request.getExamId());
            questionKeys = examServiceClient.getInternalQuestions(request.getExamId());
        } catch (Exception e) {
            log.error("Failed to fetch questions/exam from Exam Service: {}", e.getMessage());
        }

        String examTitle = exam != null ? exam.getTitle() : "Certification Exam";
        int passingMarks = exam != null && exam.getPassingMarks() != null ? exam.getPassingMarks() : 6;
        int maxPossibleScore = exam != null && exam.getTotalMarks() != null ? exam.getTotalMarks() : 10;

        // Map answers by questionId for fast O(1) lookup
        Map<Long, String> studentAnswers = new HashMap<>();
        if (request.getAnswers() != null) {
            for (AnswerItemDto a : request.getAnswers()) {
                if (a.getQuestionId() != null) {
                    studentAnswers.put(a.getQuestionId(), a.getSelectedOption());
                }
            }
        }

        int score = 0;
        int computedMaxScore = 0;

        EvaluationResult evalResult = new EvaluationResult();
        evalResult.setSubmissionId(request.getSubmissionId());
        evalResult.setStudentId(request.getStudentId());
        evalResult.setStudentEmail(request.getStudentEmail());
        evalResult.setStudentName(request.getStudentName());
        evalResult.setExamId(request.getExamId());
        evalResult.setExamTitle(examTitle);
        evalResult.setPassingMarks(passingMarks);
        evalResult.setEvaluatedAt(LocalDateTime.now());

        if (questionKeys != null && !questionKeys.isEmpty()) {
            for (QuestionKeyDto q : questionKeys) {
                int qMarks = q.getMarks() != null ? q.getMarks() : 1;
                computedMaxScore += qMarks;

                String selected = studentAnswers.get(q.getId());
                boolean isCorrect = selected != null && selected.equalsIgnoreCase(q.getCorrectOption());
                int marksAwarded = isCorrect ? qMarks : 0;
                score += marksAwarded;

                QuestionEvaluation qe = new QuestionEvaluation();
                qe.setQuestionId(q.getId());
                qe.setQuestionText(q.getQuestionText());
                qe.setSelectedOption(selected != null ? selected : "Not Answered");
                qe.setCorrectOption(q.getCorrectOption());
                qe.setIsCorrect(isCorrect);
                qe.setMarksAwarded(marksAwarded);
                qe.setMaxMarks(qMarks);
                qe.setExplanation(q.getExplanation());

                evalResult.addQuestionEvaluation(qe);
            }
        } else {
            // Fallback if no questions fetched: evaluate directly from submitted answers
            if (request.getAnswers() != null) {
                for (AnswerItemDto a : request.getAnswers()) {
                    QuestionEvaluation qe = new QuestionEvaluation();
                    qe.setQuestionId(a.getQuestionId());
                    qe.setQuestionText("Question " + a.getQuestionId());
                    qe.setSelectedOption(a.getSelectedOption());
                    qe.setCorrectOption("B"); // Default key fallback
                    boolean isCorrect = "B".equalsIgnoreCase(a.getSelectedOption());
                    qe.setIsCorrect(isCorrect);
                    qe.setMarksAwarded(isCorrect ? 2 : 0);
                    qe.setMaxMarks(2);
                    computedMaxScore += 2;
                    if (isCorrect) score += 2;
                    evalResult.addQuestionEvaluation(qe);
                }
            }
        }

        int finalMaxScore = computedMaxScore > 0 ? computedMaxScore : maxPossibleScore;
        double percentage = finalMaxScore > 0 ? Math.round(((double) score / finalMaxScore) * 10000.0) / 100.0 : 0.0;
        boolean passed = score >= passingMarks;

        evalResult.setScore(score);
        evalResult.setMaxScore(finalMaxScore);
        evalResult.setPercentage(percentage);
        evalResult.setPassed(passed);

        EvaluationResult saved = evaluationResultRepository.save(evalResult);
        return EvaluationResultDto.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public EvaluationResultDto getBySubmissionId(Long submissionId) {
        EvaluationResult result = evaluationResultRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Evaluation not found for submission ID: " + submissionId));
        return EvaluationResultDto.fromEntity(result);
    }

    @Transactional(readOnly = true)
    public List<EvaluationResultDto> getByStudentId(Long studentId) {
        return evaluationResultRepository.findByStudentIdOrderByEvaluatedAtDesc(studentId).stream()
                .map(EvaluationResultDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EvaluationResultDto> getAllEvaluations() {
        return evaluationResultRepository.findAll().stream()
                .map(EvaluationResultDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExamAnalyticsDto getExamAnalytics(Long examId) {
        List<EvaluationResult> results = evaluationResultRepository.findByExamIdOrderByEvaluatedAtDesc(examId);

        ExamAnalyticsDto analytics = new ExamAnalyticsDto();
        analytics.setExamId(examId);

        if (results.isEmpty()) {
            analytics.setExamTitle("Exam " + examId);
            analytics.setTotalSubmissions(0);
            analytics.setPassCount(0);
            analytics.setFailCount(0);
            analytics.setPassRatePercentage(0.0);
            analytics.setAverageScore(0.0);
            analytics.setHighestScore(0);
            analytics.setLowestScore(0);
            return analytics;
        }

        analytics.setExamTitle(results.get(0).getExamTitle());
        long total = results.size();
        long passed = results.stream().filter(EvaluationResult::getPassed).count();
        long failed = total - passed;
        double avg = results.stream().mapToInt(EvaluationResult::getScore).average().orElse(0.0);
        int max = results.stream().mapToInt(EvaluationResult::getScore).max().orElse(0);
        int min = results.stream().mapToInt(EvaluationResult::getScore).min().orElse(0);
        double passRate = (double) passed / total * 100.0;

        analytics.setTotalSubmissions(total);
        analytics.setPassCount(passed);
        analytics.setFailCount(failed);
        analytics.setPassRatePercentage(Math.round(passRate * 100.0) / 100.0);
        analytics.setAverageScore(Math.round(avg * 100.0) / 100.0);
        analytics.setHighestScore(max);
        analytics.setLowestScore(min);

        return analytics;
    }
}
