package com.eduassess.exam.service;

import com.eduassess.exam.dto.*;
import com.eduassess.exam.model.Exam;
import com.eduassess.exam.model.ExamStatus;
import com.eduassess.exam.model.Question;
import com.eduassess.exam.repository.ExamRepository;
import com.eduassess.exam.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExamService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;

    public ExamService(ExamRepository examRepository, QuestionRepository questionRepository) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
    }

    @Transactional(readOnly = true)
    public List<ExamDto> getAllExams() {
        return examRepository.findAll().stream()
                .map(e -> ExamDto.fromEntity(e, true))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ExamDto> getPublishedExams() {
        return examRepository.findAllByStatus(ExamStatus.PUBLISHED).stream()
                .map(e -> ExamDto.fromEntity(e, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExamDto getExamById(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found with id: " + id));
        return ExamDto.fromEntity(exam, true);
    }

    @Transactional(readOnly = true)
    public ExamPaperDto getExamPaper(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found with id: " + id));

        if (exam.getStatus() != ExamStatus.PUBLISHED) {
            throw new IllegalStateException("Exam is not currently published for taking");
        }

        return ExamPaperDto.fromEntity(exam);
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> getInternalQuestions(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found with id: " + examId));

        return exam.getQuestions().stream()
                .map(QuestionDto::fromEntity)
                .collect(Collectors.toList());
    }

    public ExamDto createExam(ExamCreateRequest request, String createdBy) {
        Exam exam = new Exam();
        exam.setTitle(request.getTitle().trim());
        exam.setDescription(request.getDescription());
        exam.setCategory(request.getCategory());
        exam.setDurationMinutes(request.getDurationMinutes());
        exam.setTotalMarks(request.getTotalMarks());
        exam.setPassingMarks(request.getPassingMarks());
        exam.setStatus(ExamStatus.PUBLISHED); // Automatically publish for immediate availability
        exam.setCreatedBy(createdBy != null ? createdBy : "Admin");

        if (request.getQuestions() != null) {
            for (QuestionCreateRequest qReq : request.getQuestions()) {
                Question question = new Question(
                        qReq.getQuestionText(),
                        qReq.getOptionA(),
                        qReq.getOptionB(),
                        qReq.getOptionC(),
                        qReq.getOptionD(),
                        qReq.getCorrectOption().toUpperCase(),
                        qReq.getMarks(),
                        qReq.getExplanation()
                );
                exam.addQuestion(question);
            }
        }

        Exam saved = examRepository.save(exam);
        return ExamDto.fromEntity(saved, true);
    }

    public ExamDto updateExam(Long id, ExamCreateRequest request) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found with id: " + id));

        exam.setTitle(request.getTitle().trim());
        exam.setDescription(request.getDescription());
        exam.setCategory(request.getCategory());
        exam.setDurationMinutes(request.getDurationMinutes());
        exam.setTotalMarks(request.getTotalMarks());
        exam.setPassingMarks(request.getPassingMarks());

        // Update questions if provided
        if (request.getQuestions() != null) {
            exam.getQuestions().clear();
            for (QuestionCreateRequest qReq : request.getQuestions()) {
                Question question = new Question(
                        qReq.getQuestionText(),
                        qReq.getOptionA(),
                        qReq.getOptionB(),
                        qReq.getOptionC(),
                        qReq.getOptionD(),
                        qReq.getCorrectOption().toUpperCase(),
                        qReq.getMarks(),
                        qReq.getExplanation()
                );
                exam.addQuestion(question);
            }
        }

        Exam updated = examRepository.save(exam);
        return ExamDto.fromEntity(updated, true);
    }

    public ExamDto publishExam(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found with id: " + id));
        exam.setStatus(ExamStatus.PUBLISHED);
        return ExamDto.fromEntity(examRepository.save(exam), true);
    }

    public ExamDto unpublishExam(Long id) {
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found with id: " + id));
        exam.setStatus(ExamStatus.DRAFT);
        return ExamDto.fromEntity(examRepository.save(exam), true);
    }

    public void deleteExam(Long id) {
        if (!examRepository.existsById(id)) {
            throw new IllegalArgumentException("Exam not found with id: " + id);
        }
        examRepository.deleteById(id);
    }

    public QuestionDto addQuestion(Long examId, QuestionCreateRequest qReq) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found with id: " + examId));

        Question question = new Question(
                qReq.getQuestionText(),
                qReq.getOptionA(),
                qReq.getOptionB(),
                qReq.getOptionC(),
                qReq.getOptionD(),
                qReq.getCorrectOption().toUpperCase(),
                qReq.getMarks(),
                qReq.getExplanation()
        );
        exam.addQuestion(question);
        Exam saved = examRepository.save(exam);
        Question savedQuestion = saved.getQuestions().get(saved.getQuestions().size() - 1);
        return QuestionDto.fromEntity(savedQuestion);
    }

    public QuestionDto updateQuestion(Long examId, Long questionId, QuestionCreateRequest qReq) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found with id: " + questionId));

        if (!question.getExam().getId().equals(examId)) {
            throw new IllegalArgumentException("Question does not belong to exam id: " + examId);
        }

        question.setQuestionText(qReq.getQuestionText());
        question.setOptionA(qReq.getOptionA());
        question.setOptionB(qReq.getOptionB());
        question.setOptionC(qReq.getOptionC());
        question.setOptionD(qReq.getOptionD());
        question.setCorrectOption(qReq.getCorrectOption().toUpperCase());
        question.setMarks(qReq.getMarks());
        question.setExplanation(qReq.getExplanation());

        return QuestionDto.fromEntity(questionRepository.save(question));
    }

    public void deleteQuestion(Long examId, Long questionId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found with id: " + examId));
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found with id: " + questionId));

        if (!question.getExam().getId().equals(examId)) {
            throw new IllegalArgumentException("Question does not belong to exam id: " + examId);
        }

        exam.removeQuestion(question);
        examRepository.save(exam);
    }
}
