package com.eduassess.submission.client;

import com.eduassess.submission.dto.ExamDetailDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "exam-service")
public interface ExamServiceClient {

    @GetMapping("/api/exams/{id}")
    ExamDetailDto getExamById(@PathVariable("id") Long id);
}
