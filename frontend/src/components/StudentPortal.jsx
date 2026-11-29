import { useCallback, useEffect, useRef, useState } from "react";
import { evaluationApi, examApi, submissionApi } from "../api";

export function StudentDashboard({ user, onStartExam, onViewEvaluation }) {
  const [exams, setExams] = useState([]);
  const [submissions, setSubmissions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [startingExamId, setStartingExamId] = useState(null);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const [examsRes, subsRes] = await Promise.all([
        examApi.getPublished(),
        submissionApi.getByStudent(user.userId),
      ]);
      setExams(examsRes.data || []);
      setSubmissions(subsRes.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message ||
          "Failed to load exams or submissions from microservices."
      );
    } finally {
      setLoading(false);
    }
  }, [user.userId]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleBegin = async (exam) => {
    setStartingExamId(exam.id);
    setError("");
    try {
      await onStartExam(exam);
    } catch (err) {
      setError(err.response?.data?.message || "Could not start examination.");
    } finally {
      setStartingExamId(null);
    }
  };

  const latestEvaluated = submissions.find((s) => s.status === "EVALUATED");

  return (
    <main className="dashboard-container">
      <section className="hero-card">
        <div>
          <span className="eyebrow">STUDENT PORTAL • JWT AUTHENTICATED</span>
          <h1>Welcome, {user.name}</h1>
          <p>
            Select a published certification exam below. Submissions are time-bounded
            and automatically evaluated across microservices.
          </p>
        </div>

        <div className="hero-stats-pair">
          <div className="hero-stat">
            <strong>{exams.length}</strong>
            <span>Available Exams</span>
          </div>
          <div className="hero-stat">
            <strong>{submissions.length}</strong>
            <span>My Attempts</span>
          </div>
        </div>
      </section>

      {error && <div className="alert-error">{error}</div>}

      {latestEvaluated && (
        <section className="last-result">
          <div>
            <span>LATEST EVALUATED RESULT</span>
            <h3>{latestEvaluated.examTitle}</h3>
            <small className="muted-text">
              Submission #{latestEvaluated.id} •{" "}
              {latestEvaluated.passed ? "PASSED" : "FAILED"} •{" "}
              {latestEvaluated.durationSecondsTaken ?? 0}s taken
            </small>
          </div>

          <div className="last-score">
            {latestEvaluated.score}/{latestEvaluated.totalMarks}
            <small>{latestEvaluated.percentage}%</small>
          </div>

          <button
            className="secondary-button"
            onClick={() => onViewEvaluation(latestEvaluated)}
          >
            View Breakdown
          </button>
        </section>
      )}

      <div className="section-title row-between">
        <div>
          <span className="eyebrow dark">EXAM SERVICE (LOAD BALANCED)</span>
          <h2>Available Examinations</h2>
        </div>
        <button className="secondary-button" onClick={loadData} disabled={loading}>
          {loading ? "Refreshing..." : "Refresh"}
        </button>
      </div>

      {loading ? (
        <div className="empty-card">Loading published exams from Exam Service...</div>
      ) : exams.length === 0 ? (
        <div className="empty-card">No published examinations available right now.</div>
      ) : (
        <div className="exam-grid">
          {exams.map((exam) => (
            <div className="exam-card" key={exam.id}>
              <div className="exam-top">
                <div className="exam-icon">📝</div>
                <span className="status-badge">{exam.status}</span>
              </div>

              <span className="subject-badge">{exam.category || "Certification"}</span>
              <h3>{exam.title}</h3>
              <p className="exam-desc">{exam.description}</p>

              <div className="exam-details">
                <span>📋 {exam.questionCount} Questions</span>
                <span>⏱ {exam.durationMinutes} Minutes</span>
                <span>
                  🏆 Pass: {exam.passingMarks}/{exam.totalMarks}
                </span>
              </div>

              <button
                className="primary-button full"
                disabled={startingExamId === exam.id}
                onClick={() => handleBegin(exam)}
              >
                {startingExamId === exam.id
                  ? "Starting Session..."
                  : "Start Examination →"}
              </button>
            </div>
          ))}
        </div>
      )}

      <section className="admin-panel" style={{ marginTop: 32 }}>
        <div className="panel-heading">
          <div>
            <span className="eyebrow dark">SUBMISSION &amp; EVALUATION HISTORY</span>
            <h2>My Past Attempts</h2>
          </div>
        </div>

        {submissions.length === 0 ? (
          <p className="muted-text">You have not attempted any examinations yet.</p>
        ) : (
          <div className="admin-table">
            <div className="table-header cols-6">
              <span>Submission</span>
              <span>Examination</span>
              <span>Status</span>
              <span>Score</span>
              <span>Time Taken</span>
              <span>Action</span>
            </div>
            {submissions.map((sub) => (
              <div className="table-row cols-6" key={sub.id}>
                <strong>#{sub.id}</strong>
                <span>{sub.examTitle}</span>
                <span>
                  <span
                    className={`pill ${
                      sub.status === "EVALUATED"
                        ? sub.passed
                          ? "pill-green"
                          : "pill-red"
                        : sub.status === "EXPIRED"
                        ? "pill-red"
                        : "pill-amber"
                    }`}
                  >
                    {sub.status}
                  </span>
                </span>
                <span>
                  {sub.score !== null && sub.score !== undefined
                    ? `${sub.score}/${sub.totalMarks} (${sub.percentage}%)`
                    : "-"}
                </span>
                <span>
                  {sub.durationSecondsTaken != null
                    ? `${sub.durationSecondsTaken}s`
                    : "-"}
                </span>
                <div>
                  {sub.status === "EVALUATED" ? (
                    <button
                      className="secondary-button"
                      onClick={() => onViewEvaluation(sub)}
                    >
                      Scorecard
                    </button>
                  ) : (
                    <span className="muted-text">—</span>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </main>
  );
}

export function ExamRunner({ paper, submission, onSubmitted, onCancel }) {
  const [currentIndex, setCurrentIndex] = useState(0);
  const [answers, setAnswers] = useState({});
  const [timeLeft, setTimeLeft] = useState((paper.durationMinutes || 10) * 60);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const answersRef = useRef(answers);
  const submittedOnceRef = useRef(false);

  useEffect(() => {
    answersRef.current = answers;
  }, [answers]);

  const handleSubmit = useCallback(async () => {
    if (submittedOnceRef.current) return;
    submittedOnceRef.current = true;
    setSubmitting(true);
    setError("");
    try {
      const answerPayload = Object.entries(answersRef.current).map(
        ([questionId, selectedOption]) => ({
          questionId: Number(questionId),
          selectedOption,
        })
      );
      const res = await submissionApi.submit({
        submissionId: submission.id,
        answers: answerPayload,
      });
      await onSubmitted(res.data);
    } catch (err) {
      submittedOnceRef.current = false;
      setSubmitting(false);
      setError(err.response?.data?.message || "Failed to submit answers.");
    }
  }, [onSubmitted, submission.id]);

  useEffect(() => {
    const timer = setInterval(() => {
      setTimeLeft((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          setTimeout(() => {
            handleSubmit();
          }, 0);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(timer);
  }, [handleSubmit]);

  const questions = paper.questions || [];
  const question = questions[currentIndex];

  if (!question) {
    return (
      <div className="dashboard-container">
        <div className="empty-card">
          <h3>This exam currently has no questions.</h3>
          <button className="primary-button" onClick={onCancel}>
            Back to Dashboard
          </button>
        </div>
      </div>
    );
  }

  const options = [
    { key: "A", text: question.optionA },
    { key: "B", text: question.optionB },
    { key: "C", text: question.optionC },
    { key: "D", text: question.optionD },
  ];

  const minutes = Math.floor(timeLeft / 60);
  const seconds = timeLeft % 60;
  const progress = ((currentIndex + 1) / questions.length) * 100;

  return (
    <div className="exam-page">
      <header className="exam-navbar">
        <div className="brand">
          <div className="brand-logo">E</div>
          <div>
            <span>EduAssess</span>
            <small className="brand-sub">Submission #{submission.id}</small>
          </div>
        </div>

        <div className="exam-nav-right">
          <div className={timeLeft <= 60 ? "timer danger" : "timer"}>
            ⏱ {String(minutes).padStart(2, "0")}:{String(seconds).padStart(2, "0")}
          </div>
        </div>
      </header>

      <main className="exam-container">
        {error && <div className="alert-error">{error}</div>}

        <div className="exam-header">
          <div>
            <span className="eyebrow dark">
              {paper.category || "LIVE EXAMINATION"}
            </span>
            <h1>{paper.title}</h1>
          </div>
          <div className="question-count">
            Question {currentIndex + 1} of {questions.length} • {question.marks}{" "}
            marks
          </div>
        </div>

        <div className="progress-background">
          <div className="progress-fill" style={{ width: `${progress}%` }} />
        </div>

        <div className="question-layout">
          <div className="question-card">
            <div className="question-number">Question {currentIndex + 1}</div>
            <h2>{question.questionText}</h2>

            <div className="options-list">
              {options.map((opt) => {
                const selected = answers[question.id] === opt.key;
                return (
                  <button
                    key={opt.key}
                    type="button"
                    className={
                      selected ? "answer-option selected" : "answer-option"
                    }
                    onClick={() =>
                      setAnswers({ ...answers, [question.id]: opt.key })
                    }
                  >
                    <span className="option-letter">{opt.key}</span>
                    <span>{opt.text}</span>
                  </button>
                );
              })}
            </div>

            <div className="exam-navigation">
              <button
                type="button"
                className="secondary-button"
                disabled={currentIndex === 0}
                onClick={() => setCurrentIndex(currentIndex - 1)}
              >
                ← Previous
              </button>

              <div className="nav-actions-right">
                {currentIndex < questions.length - 1 ? (
                  <button
                    type="button"
                    className="primary-button"
                    onClick={() => setCurrentIndex(currentIndex + 1)}
                  >
                    Next →
                  </button>
                ) : null}

                <button
                  type="button"
                  className="submit-button"
                  disabled={submitting}
                  onClick={handleSubmit}
                >
                  {submitting ? "Evaluating..." : "Submit Examination"}
                </button>
              </div>
            </div>
          </div>

          <aside className="question-panel">
            <h3>Question Palette</h3>
            <div className="question-numbers">
              {questions.map((q, idx) => (
                <button
                  key={q.id}
                  type="button"
                  className={
                    currentIndex === idx
                      ? "question-number-button active"
                      : answers[q.id]
                      ? "question-number-button answered"
                      : "question-number-button"
                  }
                  onClick={() => setCurrentIndex(idx)}
                >
                  {idx + 1}
                </button>
              ))}
            </div>

            <div className="legend">
              <span>
                <i className="dot answered-dot" />
                Answered ({Object.keys(answers).length}/{questions.length})
              </span>
              <span>
                <i className="dot" />
                Not Answered
              </span>
            </div>
          </aside>
        </div>
      </main>
    </div>
  );
}

export function ResultPage({ submission, goDashboard }) {
  const [evaluation, setEvaluation] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    async function fetchEval() {
      setLoading(true);
      try {
        const res = await evaluationApi.getBySubmission(submission.id);
        if (active) setEvaluation(res.data);
      } catch {
        // Submission may be EXPIRED without an evaluation record
      } finally {
        if (active) setLoading(false);
      }
    }
    fetchEval();
    return () => {
      active = false;
    };
  }, [submission.id]);

  const score = evaluation?.score ?? submission.score ?? 0;
  const maxScore = evaluation?.maxScore ?? submission.totalMarks ?? 0;
  const percentage = evaluation?.percentage ?? submission.percentage ?? 0;
  const passed = evaluation?.passed ?? submission.passed ?? false;
  const examTitle = evaluation?.examTitle ?? submission.examTitle;

  return (
    <main className="result-container" style={{ flexDirection: "column", gap: 24 }}>
      <div className="result-card">
        <div
          className="result-icon"
          style={
            passed
              ? undefined
              : { background: "#fee2e2", color: "#dc2626" }
          }
        >
          {passed ? "✓" : "✕"}
        </div>

        <span className="eyebrow dark">
          AUTOMATED EVALUATION ENGINE • SUBMISSION #{submission.id}
        </span>

        <h1>
          {submission.status === "EXPIRED"
            ? "Time Limit Exceeded"
            : passed
            ? "Certification Passed"
            : "Assessment Completed"}
        </h1>

        <p className="result-exam">{examTitle}</p>

        <div className="result-score">
          <strong>{score}</strong>
          <span>/ {maxScore}</span>
        </div>

        <div className={passed ? "result-status passed" : "result-status"}>
          {percentage}% — {passed ? "PASSED" : "NOT PASSED"}
        </div>

        <p className="evaluation-message">
          Processed via Submission Service → Evaluation Service → Exam Service
          inter-service pipeline.
        </p>

        <div className="result-details">
          <div>
            <strong>Status</strong>
            <span>{submission.status}</span>
          </div>
          <div>
            <strong>Time Taken</strong>
            <span>{submission.durationSecondsTaken ?? 0}s</span>
          </div>
          <div>
            <strong>Passing Marks</strong>
            <span>{evaluation?.passingMarks ?? "-"}</span>
          </div>
        </div>

        <button className="primary-button" onClick={goDashboard}>
          Back to Student Portal
        </button>
      </div>

      {!loading && evaluation?.questionEvaluations?.length > 0 && (
        <section className="admin-panel" style={{ width: "100%" }}>
          <div className="panel-heading">
            <div>
              <span className="eyebrow dark">QUESTION-BY-QUESTION BREAKDOWN</span>
              <h2>Detailed Evaluation Scorecard</h2>
            </div>
          </div>

          <div className="breakdown-list">
            {evaluation.questionEvaluations.map((qe, idx) => (
              <div
                key={qe.questionId || idx}
                className={`breakdown-item ${qe.isCorrect ? "correct" : "wrong"}`}
              >
                <div className="breakdown-top">
                  <strong>
                    Q{idx + 1}. {qe.questionText}
                  </strong>
                  <span className={`pill ${qe.isCorrect ? "pill-green" : "pill-red"}`}>
                    {qe.isCorrect ? "Correct" : "Incorrect"} ({qe.marksAwarded}/
                    {qe.maxMarks})
                  </span>
                </div>
                <div className="breakdown-meta">
                  <span>
                    Your Answer: <strong>{qe.selectedOption}</strong>
                  </span>
                  <span>
                    Correct Answer: <strong>{qe.correctOption}</strong>
                  </span>
                </div>
                {qe.explanation && (
                  <p className="breakdown-explanation">{qe.explanation}</p>
                )}
              </div>
            ))}
          </div>
        </section>
      )}
    </main>
  );
}
