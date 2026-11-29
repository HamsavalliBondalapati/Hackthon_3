package com.eduassess.submission;

import com.eduassess.submission.client.EvaluationServiceClient;
import com.eduassess.submission.client.ExamServiceClient;
import com.eduassess.submission.dto.*;
import com.eduassess.submission.model.Submission;
import com.eduassess.submission.model.SubmissionStatus;
import com.eduassess.submission.repository.SubmissionRepository;
import com.eduassess.submission.service.SubmissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SubmissionServiceTests {

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExamServiceClient examServiceClient;

    @MockBean
    private EvaluationServiceClient evaluationServiceClient;

    @Test
    void testStartAndSubmitExamFlow() {
        ExamDetailDto mockExam = new ExamDetailDto();
        mockExam.setId(1L);
        mockExam.setTitle("Mock Exam");
        mockExam.setDurationMinutes(30);
        mockExam.setTotalMarks(10);
        mockExam.setPassingMarks(6);

        when(examServiceClient.getExamById(1L)).thenReturn(mockExam);

        EvaluationResponse mockEval = new EvaluationResponse();
        mockEval.setSubmissionId(1L);
        mockEval.setScore(8);
        mockEval.setMaxScore(10);
        mockEval.setPercentage(80.0);
        mockEval.setPassed(true);
        mockEval.setEvaluatedAt(LocalDateTime.now());

        when(evaluationServiceClient.evaluateSubmission(any())).thenReturn(mockEval);

        StartExamRequest startRequest = new StartExamRequest();
        startRequest.setExamId(1L);
        startRequest.setStudentId(101L);
        startRequest.setStudentEmail("student@test.com");
        startRequest.setStudentName("Test Student");

        SubmissionDto started = submissionService.startExam(startRequest);
        assertNotNull(started.getId());
        assertEquals(SubmissionStatus.IN_PROGRESS, started.getStatus());

        SubmitExamRequest submitRequest = new SubmitExamRequest(
                started.getId(),
                List.of(new AnswerItemDto(1L, "B"), new AnswerItemDto(2L, "C"))
        );

        SubmissionDto submitted = submissionService.submitExam(submitRequest);
        assertEquals(SubmissionStatus.EVALUATED, submitted.getStatus());
        assertEquals(8, submitted.getScore());
        assertTrue(submitted.getPassed());
    }

    @Test
    void testExpiredSubmissionEnforcement() {
        ExamDetailDto shortExam = new ExamDetailDto();
        shortExam.setId(2L);
        shortExam.setTitle("Timed Exam");
        shortExam.setDurationMinutes(5);
        shortExam.setTotalMarks(10);
        shortExam.setPassingMarks(5);
        when(examServiceClient.getExamById(2L)).thenReturn(shortExam);

        Submission lateSubmission = new Submission();
        lateSubmission.setStudentId(202L);
        lateSubmission.setStudentEmail("late@test.com");
        lateSubmission.setStudentName("Late Student");
        lateSubmission.setExamId(2L);
        lateSubmission.setExamTitle("Timed Exam");
        lateSubmission.setTotalMarks(10);
        lateSubmission.setStartedAt(LocalDateTime.now().minusMinutes(10)); // 10 min > 5 min + 2 min grace
        lateSubmission.setStatus(SubmissionStatus.IN_PROGRESS);
        lateSubmission = submissionRepository.save(lateSubmission);

        SubmitExamRequest submitRequest = new SubmitExamRequest(
                lateSubmission.getId(),
                List.of(new AnswerItemDto(1L, "A"))
        );

        SubmissionDto result = submissionService.submitExam(submitRequest);
        assertEquals(SubmissionStatus.EXPIRED, result.getStatus());
        assertEquals(0, result.getScore());
        assertFalse(result.getPassed());
    }

    @Test
    void testControllerStartWithGatewayHeadersAndInstanceEndpoint() throws Exception {
        ExamDetailDto mockExam = new ExamDetailDto();
        mockExam.setId(1L);
        mockExam.setTitle("Gateway Header Exam");
        mockExam.setDurationMinutes(15);
        mockExam.setTotalMarks(10);
        when(examServiceClient.getExamById(1L)).thenReturn(mockExam);

        StartExamRequest req = new StartExamRequest();
        req.setExamId(1L);

        mockMvc.perform(post("/api/submissions/start")
                        .header("X-User-Id", "77")
                        .header("X-User-Email", "header.student@eduassess.com")
                        .header("X-User-Name", "Header Student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(77))
                .andExpect(jsonPath("$.studentEmail").value("header.student@eduassess.com"))
                .andExpect(jsonPath("$.studentName").value("Header Student"));

        mockMvc.perform(get("/api/submissions/instance"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Service-Instance"))
                .andExpect(jsonPath("$.service").value("submission-service"));
    }
}
