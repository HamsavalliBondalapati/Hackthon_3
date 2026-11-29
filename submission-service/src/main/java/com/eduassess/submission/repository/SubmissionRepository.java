package com.eduassess.submission.repository;

import com.eduassess.submission.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByStudentIdOrderByStartedAtDesc(Long studentId);
    List<Submission> findByExamIdOrderBySubmittedAtDesc(Long examId);
    Optional<Submission> findFirstByStudentIdAndExamIdOrderByStartedAtDesc(Long studentId, Long examId);
}
