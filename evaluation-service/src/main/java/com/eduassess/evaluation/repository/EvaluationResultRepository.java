package com.eduassess.evaluation.repository;

import com.eduassess.evaluation.model.EvaluationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationResultRepository extends JpaRepository<EvaluationResult, Long> {
    Optional<EvaluationResult> findBySubmissionId(Long submissionId);
    List<EvaluationResult> findByStudentIdOrderByEvaluatedAtDesc(Long studentId);
    List<EvaluationResult> findByExamIdOrderByEvaluatedAtDesc(Long examId);
}
