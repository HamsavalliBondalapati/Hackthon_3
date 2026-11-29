package com.eduassess.evaluation;

import com.eduassess.evaluation.client.ExamServiceClient;
import com.eduassess.evaluation.dto.*;
import com.eduassess.evaluation.service.EvaluationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EvaluationServiceTests {

    @Autowired
    private EvaluationService evaluationService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExamServiceClient examServiceClient;

    @Test
    void testEvaluationScoringCalculationAndAnalytics() throws Exception {
        ExamDetailDto exam = new ExamDetailDto();
        exam.setId(10L);
        exam.setTitle("Microservices Mastery");
        exam.setTotalMarks(4);
        exam.setPassingMarks(2);
        when(examServiceClient.getExamById(10L)).thenReturn(exam);

        QuestionKeyDto q1 = new QuestionKeyDto();
        q1.setId(101L);
        q1.setQuestionText("What is Eureka?");
        q1.setCorrectOption("B");
        q1.setMarks(2);

        QuestionKeyDto q2 = new QuestionKeyDto();
        q2.setId(102L);
        q2.setQuestionText("What is Spring Cloud Gateway?");
        q2.setCorrectOption("C");
        q2.setMarks(2);

        when(examServiceClient.getInternalQuestions(10L)).thenReturn(List.of(q1, q2));

        EvaluationRequest req = new EvaluationRequest();
        req.setSubmissionId(999L);
        req.setExamId(10L);
        req.setStudentId(1L);
        req.setStudentEmail("student@test.com");
        req.setStudentName("Test Student");
        req.setAnswers(List.of(
                new AnswerItemDto(101L, "B"), // correct -> 2
                new AnswerItemDto(102L, "A")  // wrong -> 0
        ));

        EvaluationResultDto result = evaluationService.evaluateSubmission(req);

        assertEquals(2, result.getScore());
        assertEquals(4, result.getMaxScore());
        assertEquals(50.0, result.getPercentage());
        assertTrue(result.getPassed());
        assertEquals(2, result.getQuestionEvaluations().size());

        // Second failing submission via REST endpoint
        EvaluationRequest failReq = new EvaluationRequest();
        failReq.setSubmissionId(1000L);
        failReq.setExamId(10L);
        failReq.setStudentId(2L);
        failReq.setStudentEmail("fail@test.com");
        failReq.setStudentName("Fail Student");
        failReq.setAnswers(List.of(new AnswerItemDto(101L, "A"))); // 0 marks, q2 unanswered

        mockMvc.perform(post("/api/evaluations/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(failReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(0))
                .andExpect(jsonPath("$.passed").value(false));

        // Analytics check
        mockMvc.perform(get("/api/evaluations/exam/10/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSubmissions").value(2))
                .andExpect(jsonPath("$.passCount").value(1))
                .andExpect(jsonPath("$.failCount").value(1))
                .andExpect(jsonPath("$.passRatePercentage").value(50.0));

        mockMvc.perform(get("/api/evaluations/instance"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Service-Instance"))
                .andExpect(jsonPath("$.service").value("evaluation-service"));
    }
}
