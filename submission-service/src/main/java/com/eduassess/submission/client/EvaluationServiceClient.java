package com.eduassess.submission.client;

import com.eduassess.submission.dto.EvaluationRequest;
import com.eduassess.submission.dto.EvaluationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "evaluation-service")
public interface EvaluationServiceClient {

    @PostMapping("/api/evaluations/evaluate")
    EvaluationResponse evaluateSubmission(@RequestBody EvaluationRequest request);
}
