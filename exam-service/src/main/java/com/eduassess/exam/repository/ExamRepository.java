package com.eduassess.exam.repository;

import com.eduassess.exam.model.Exam;
import com.eduassess.exam.model.ExamStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<ExamStatus> findByStatus(ExamStatus status);
    List<Exam> findAllByStatus(ExamStatus status);
}
