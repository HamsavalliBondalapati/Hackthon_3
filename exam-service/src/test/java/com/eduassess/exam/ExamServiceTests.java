package com.eduassess.exam;

import com.eduassess.exam.dto.*;
import com.eduassess.exam.model.ExamStatus;
import com.eduassess.exam.service.ExamService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ExamServiceTests {

    @Autowired
    private ExamService examService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testPreloadedExamsExist() {
        List<ExamDto> exams = examService.getAllExams();
        assertFalse(exams.isEmpty());
        assertTrue(exams.size() >= 2);
    }

    @Test
    void testExamPaperSanitized() {
        List<ExamDto> exams = examService.getPublishedExams();
        assertFalse(exams.isEmpty());

        Long examId = exams.get(0).getId();
        ExamPaperDto paper = examService.getExamPaper(examId);

        assertNotNull(paper);
        assertFalse(paper.getQuestions().isEmpty());
        assertNotNull(paper.getQuestions().get(0).getQuestionText());
    }

    @Test
    void testFullExamAndQuestionCrudLifecycle() throws Exception {
        QuestionCreateRequest q1 = new QuestionCreateRequest();
        q1.setQuestionText("Which protocol does HTTP/2 multiplex over?");
        q1.setOptionA("UDP");
        q1.setOptionB("Single TCP connection");
        q1.setOptionC("ICMP");
        q1.setOptionD("ARP");
        q1.setCorrectOption("B");
        q1.setMarks(5);
        q1.setExplanation("HTTP/2 multiplexes streams over a single TCP connection.");

        ExamCreateRequest createRequest = new ExamCreateRequest();
        createRequest.setTitle("Integration Test Exam");
        createRequest.setDescription("Automated CRUD lifecycle test");
        createRequest.setCategory("Testing");
        createRequest.setDurationMinutes(20);
        createRequest.setTotalMarks(5);
        createRequest.setPassingMarks(3);
        createRequest.setQuestions(List.of(q1));

        // Create via MockMvc
        String createBody = mockMvc.perform(post("/api/exams")
                        .header("X-User-Email", "admin@eduassess.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Integration Test Exam"))
                .andReturn().getResponse().getContentAsString();

        ExamDto created = objectMapper.readValue(createBody, ExamDto.class);
        Long examId = created.getId();
        assertNotNull(examId);
        assertEquals(1, created.getQuestionCount());

        // Add a second question
        QuestionCreateRequest q2 = new QuestionCreateRequest();
        q2.setQuestionText("What port does Eureka run on by default?");
        q2.setOptionA("8080");
        q2.setOptionB("8761");
        q2.setOptionC("5432");
        q2.setOptionD("3306");
        q2.setCorrectOption("B");
        q2.setMarks(5);

        QuestionDto addedQ = examService.addQuestion(examId, q2);
        assertNotNull(addedQ.getId());

        // Update the added question
        q2.setCorrectOption("B");
        q2.setMarks(10);
        QuestionDto updatedQ = examService.updateQuestion(examId, addedQ.getId(), q2);
        assertEquals(10, updatedQ.getMarks());

        // Unpublish & re-publish
        ExamDto unpublished = examService.unpublishExam(examId);
        assertEquals(ExamStatus.DRAFT, unpublished.getStatus());
        ExamDto published = examService.publishExam(examId);
        assertEquals(ExamStatus.PUBLISHED, published.getStatus());

        // Delete question then delete exam (cleanup)
        examService.deleteQuestion(examId, addedQ.getId());
        assertEquals(1, examService.getExamById(examId).getQuestionCount());

        mockMvc.perform(delete("/api/exams/" + examId))
                .andExpect(status().isOk());
        assertThrows(IllegalArgumentException.class, () -> examService.getExamById(examId));
    }

    @Test
    void testInstanceEndpointReturnsPortHeader() throws Exception {
        mockMvc.perform(get("/api/exams/instance"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Service-Instance"))
                .andExpect(jsonPath("$.service").value("exam-service"));
    }
}
