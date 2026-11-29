package com.eduassess.exam.controller;

import com.eduassess.exam.dto.*;
import com.eduassess.exam.service.ExamService;
import jakarta.validation.Valid;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exams")
@CrossOrigin(origins = "*")
public class ExamController {

    private final ExamService examService;
    private final Environment environment;

    public ExamController(ExamService examService, Environment environment) {
        this.examService = examService;
        this.environment = environment;
    }

    @GetMapping("/instance")
    public ResponseEntity<Map<String, Object>> getInstanceInfo() {
        String port = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "8082"));
        return ResponseEntity.ok(Map.of(
                "service", "exam-service",
                "port", port,
                "instanceId", "exam-service:" + port,
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @GetMapping
    public ResponseEntity<List<ExamDto>> getAllExams() {
        return ResponseEntity.ok(examService.getAllExams());
    }

    @GetMapping("/published")
    public ResponseEntity<List<ExamDto>> getPublishedExams() {
        return ResponseEntity.ok(examService.getPublishedExams());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getExamById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(examService.getExamById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}/paper")
    public ResponseEntity<?> getExamPaper(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(examService.getExamPaper(id));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}/questions/internal")
    public ResponseEntity<?> getInternalQuestions(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(examService.getInternalQuestions(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createExam(@Valid @RequestBody ExamCreateRequest request,
                                        @RequestHeader(value = "X-User-Email", required = false) String createdBy) {
        try {
            ExamDto created = examService.createExam(request, createdBy);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateExam(@PathVariable Long id, @Valid @RequestBody ExamCreateRequest request) {
        try {
            ExamDto updated = examService.updateExam(id, request);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/publish")
    public ResponseEntity<?> publishExam(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(examService.publishExam(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/unpublish")
    public ResponseEntity<?> unpublishExam(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(examService.unpublishExam(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExam(@PathVariable Long id) {
        try {
            examService.deleteExam(id);
            return ResponseEntity.ok(Map.of("message", "Exam deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/questions")
    public ResponseEntity<?> addQuestion(@PathVariable Long id, @Valid @RequestBody QuestionCreateRequest request) {
        try {
            QuestionDto created = examService.addQuestion(id, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/questions/{questionId}")
    public ResponseEntity<?> updateQuestion(@PathVariable Long id,
                                            @PathVariable Long questionId,
                                            @Valid @RequestBody QuestionCreateRequest request) {
        try {
            QuestionDto updated = examService.updateQuestion(id, questionId, request);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/questions/{questionId}")
    public ResponseEntity<?> deleteQuestion(@PathVariable Long id, @PathVariable Long questionId) {
        try {
            examService.deleteQuestion(id, questionId);
            return ResponseEntity.ok(Map.of("message", "Question deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }
}
