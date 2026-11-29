package com.eduassess.submission.controller;

import com.eduassess.submission.dto.StartExamRequest;
import com.eduassess.submission.dto.SubmissionDto;
import com.eduassess.submission.dto.SubmitExamRequest;
import com.eduassess.submission.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/submissions")
@CrossOrigin(origins = "*")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final Environment environment;

    public SubmissionController(SubmissionService submissionService, Environment environment) {
        this.submissionService = submissionService;
        this.environment = environment;
    }

    @GetMapping("/instance")
    public ResponseEntity<Map<String, Object>> getInstanceInfo() {
        String port = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "8083"));
        return ResponseEntity.ok(Map.of(
                "service", "submission-service",
                "port", port,
                "instanceId", "submission-service:" + port,
                "timestamp", LocalDateTime.now().toString()
        ));
    }

    @PostMapping("/start")
    public ResponseEntity<?> startExam(
            @Valid @RequestBody StartExamRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String headerUserId,
            @RequestHeader(value = "X-User-Email", required = false) String headerUserEmail,
            @RequestHeader(value = "X-User-Name", required = false) String headerUserName) {
        try {
            if (headerUserId != null && !headerUserId.isBlank() && request.getStudentId() == null) {
                request.setStudentId(Long.parseLong(headerUserId));
            }
            if (headerUserEmail != null && !headerUserEmail.isBlank() && request.getStudentEmail() == null) {
                request.setStudentEmail(headerUserEmail);
            }
            if (headerUserName != null && !headerUserName.isBlank() && (request.getStudentName() == null || request.getStudentName().isBlank())) {
                request.setStudentName(headerUserName);
            }
            if (request.getStudentId() == null) {
                request.setStudentId(1L); // Default fallback if running standalone
            }
            if (request.getStudentEmail() == null) {
                request.setStudentEmail("student@eduassess.com");
            }

            SubmissionDto dto = submissionService.startExam(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(dto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitExam(@Valid @RequestBody SubmitExamRequest request) {
        try {
            SubmissionDto dto = submissionService.submitExam(request);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSubmissionById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(submissionService.getSubmissionById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<SubmissionDto>> getSubmissionsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByStudent(studentId));
    }

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<SubmissionDto>> getSubmissionsByExam(@PathVariable Long examId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByExam(examId));
    }

    @GetMapping
    public ResponseEntity<List<SubmissionDto>> getAllSubmissions() {
        return ResponseEntity.ok(submissionService.getAllSubmissions());
    }
}
