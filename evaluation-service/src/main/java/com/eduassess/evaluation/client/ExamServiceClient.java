package com.eduassess.evaluation.client;

import com.eduassess.evaluation.dto.ExamDetailDto;
import com.eduassess.evaluation.dto.QuestionKeyDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "exam-service")
public interface ExamServiceClient {

    @GetMapping("/api/exams/{id}")
    ExamDetailDto getExamById(@PathVariable("id") Long id);

    @GetMapping("/api/exams/{id}/questions/internal")
    List<QuestionKeyDto> getInternalQuestions(@PathVariable("id") Long id);
}
