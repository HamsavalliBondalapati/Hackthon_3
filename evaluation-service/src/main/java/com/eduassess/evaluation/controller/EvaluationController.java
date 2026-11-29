package com.eduassess.evaluation.controller;

import com.eduassess.evaluation.dto.EvaluationRequest;
import com.eduassess.evaluation.dto.EvaluationResultDto;
import com.eduassess.evaluation.dto.ExamAnalyticsDto;
import com.eduassess.evaluation.service.EvaluationService;
import jakarta.validation.Valid;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluations")
@CrossOrigin(origins = "*")
public class EvaluationController {

    private final EvaluationService evaluationService;
    private final Environment environment;

    public EvaluationController(EvaluationService evaluationService, Environment environment) {
        this.evaluationService = evaluationService;
        this.environment = environment;
    }

    @GetMapping("/instance")
    public ResponseEntity<Map<String, Object>> getInstanceInfo() {
        String port = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "8084"));
        return ResponseEntity.ok(Map.of(
                "service", "evaluation-service",
                "port", port,
                "instanceId", "evaluation-service:" + port,
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @PostMapping("/evaluate")
    public ResponseEntity<?> evaluateSubmission(@Valid @RequestBody EvaluationRequest request) {
        try {
            EvaluationResultDto result = evaluationService.evaluateSubmission(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/submission/{submissionId}")
    public ResponseEntity<?> getBySubmissionId(@PathVariable Long submissionId) {
        try {
            return ResponseEntity.ok(evaluationService.getBySubmissionId(submissionId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EvaluationResultDto>> getByStudentId(@PathVariable Long studentId) {
        return ResponseEntity.ok(evaluationService.getByStudentId(studentId));
    }

    @GetMapping("/exam/{examId}/analytics")
    public ResponseEntity<ExamAnalyticsDto> getExamAnalytics(@PathVariable Long examId) {
        return ResponseEntity.ok(evaluationService.getExamAnalytics(examId));
    }

    @GetMapping
    public ResponseEntity<List<EvaluationResultDto>> getAllEvaluations() {
        return ResponseEntity.ok(evaluationService.getAllEvaluations());
    }
}
