import { useCallback, useEffect, useState } from "react";
import { evaluationApi, examApi, submissionApi } from "../api";

const EMPTY_EXAM_FORM = {
  title: "",
  description: "",
  category: "Cloud & Microservices",
  durationMinutes: 15,
  totalMarks: 10,
  passingMarks: 6,
};

const EMPTY_QUESTION_FORM = {
  questionText: "",
  optionA: "",
  optionB: "",
  optionC: "",
  optionD: "",
  correctOption: "A",
  marks: 2,
  explanation: "",
};

export default function AdminPortal() {
  const [exams, setExams] = useState([]);
  const [submissions, setSubmissions] = useState([]);
  const [evaluations, setEvaluations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  // Exam create/edit modal state
  const [examModalOpen, setExamModalOpen] = useState(false);
  const [editingExamId, setEditingExamId] = useState(null);
  const [examForm, setExamForm] = useState(EMPTY_EXAM_FORM);

  // Question manager modal state
  const [managingExam, setManagingExam] = useState(null);
  const [editingQuestionId, setEditingQuestionId] = useState(null);
  const [questionForm, setQuestionForm] = useState(EMPTY_QUESTION_FORM);

  // Analytics modal state
  const [analytics, setAnalytics] = useState(null);

  // Sub-tab inside admin ("exams" | "submissions")
  const [adminView, setAdminView] = useState("exams");

  const loadAll = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const [examsRes, subsRes, evalsRes] = await Promise.all([
        examApi.getAll(),
        submissionApi.getAll(),
        evaluationApi.getAll(),
      ]);
      setExams(examsRes.data || []);
      setSubmissions(subsRes.data || []);
      setEvaluations(evalsRes.data || []);
    } catch (err) {
      setError(
        err.response?.data?.message || "Failed to load admin console data."
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const showNotice = (msg) => {
    setNotice(msg);
    setTimeout(() => setNotice(""), 4000);
  };

  /* ================= EXAM CRUD ================= */
  const openCreateExam = () => {
    setEditingExamId(null);
    setExamForm(EMPTY_EXAM_FORM);
    setExamModalOpen(true);
  };

  const openEditExam = (exam) => {
    setEditingExamId(exam.id);
    setExamForm({
      title: exam.title || "",
      description: exam.description || "",
      category: exam.category || "",
      durationMinutes: exam.durationMinutes || 15,
      totalMarks: exam.totalMarks || 10,
      passingMarks: exam.passingMarks || 6,
    });
    setExamModalOpen(true);
  };

  const saveExam = async (e) => {
    e.preventDefault();
    setError("");
    try {
      const payload = {
        ...examForm,
        durationMinutes: Number(examForm.durationMinutes),
        totalMarks: Number(examForm.totalMarks),
        passingMarks: Number(examForm.passingMarks),
      };
      if (editingExamId) {
        await examApi.update(editingExamId, payload);
        showNotice("Exam updated successfully via API Gateway.");
      } else {
        await examApi.create(payload);
        showNotice("New exam created & published via Exam Service.");
      }
      setExamModalOpen(false);
      await loadAll();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to save exam.");
    }
  };

  const togglePublish = async (exam) => {
    try {
      if (exam.status === "PUBLISHED") {
        await examApi.unpublish(exam.id);
        showNotice(`Unpublished "${exam.title}".`);
      } else {
        await examApi.publish(exam.id);
        showNotice(`Published "${exam.title}".`);
      }
      await loadAll();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to update exam status.");
    }
  };

  const deleteExam = async (exam) => {
    if (!window.confirm(`Delete "${exam.title}" and all its questions?`)) return;
    try {
      await examApi.remove(exam.id);
      showNotice(`Deleted "${exam.title}".`);
      await loadAll();
    } catch (err) {
      setError(err.response?.data?.message || "Failed to delete exam.");
    }
  };

  /* ================= QUESTION CRUD ================= */
  const openQuestionManager = async (exam) => {
    try {
      const res = await examApi.getById(exam.id);
      setManagingExam(res.data);
      setEditingQuestionId(null);
      setQuestionForm(EMPTY_QUESTION_FORM);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to load exam questions.");
    }
  };

  const refreshManagingExam = async (examId) => {
    const res = await examApi.getById(examId);
    setManagingExam(res.data);
    await loadAll();
  };

  const saveQuestion = async (e) => {
    e.preventDefault();
    if (!managingExam) return;
    try {
      const payload = { ...questionForm, marks: Number(questionForm.marks) };
      if (editingQuestionId) {
        await examApi.updateQuestion(managingExam.id, editingQuestionId, payload);
        showNotice("Question updated.");
      } else {
        await examApi.addQuestion(managingExam.id, payload);
        showNotice("Question added to question bank.");
      }
      setEditingQuestionId(null);
      setQuestionForm(EMPTY_QUESTION_FORM);
      await refreshManagingExam(managingExam.id);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to save question.");
    }
  };

  const startEditQuestion = (q) => {
    setEditingQuestionId(q.id);
    setQuestionForm({
      questionText: q.questionText,
      optionA: q.optionA,
      optionB: q.optionB,
      optionC: q.optionC,
      optionD: q.optionD,
      correctOption: q.correctOption || "A",
      marks: q.marks || 2,
      explanation: q.explanation || "",
    });
  };

  const deleteQuestion = async (qId) => {
    if (!managingExam) return;
    try {
      await examApi.deleteQuestion(managingExam.id, qId);
      showNotice("Question deleted.");
      await refreshManagingExam(managingExam.id);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to delete question.");
    }
  };

  const openAnalytics = async (exam) => {
    try {
      const res = await evaluationApi.getAnalytics(exam.id);
      setAnalytics(res.data);
    } catch (err) {
      setError(err.response?.data?.message || "Failed to fetch exam analytics.");
    }
  };

  const totalQuestions = exams.reduce((sum, e) => sum + (e.questionCount || 0), 0);

  return (
    <main className="dashboard-container">
      <section className="hero-card admin-hero">
        <div>
          <span className="eyebrow">ADMINISTRATION • ROLE: ADMIN</span>
          <h1>Examination &amp; Evaluation Control Center</h1>
          <p>
            Full CRUD for exams and question banks (PostgreSQL) plus real-time
            submission &amp; automated evaluation monitoring.
          </p>
        </div>
        <div className="admin-icon">⚙️</div>
      </section>

      {error && <div className="alert-error">{error}</div>}
      {notice && <div className="alert-success">{notice}</div>}

      <div className="admin-stat-grid">
        <div className="admin-stat-card">
          <span>TOTAL EXAMS</span>
          <strong>{exams.length}</strong>
        </div>
        <div className="admin-stat-card">
          <span>QUESTION BANK</span>
          <strong>{totalQuestions}</strong>
        </div>
        <div className="admin-stat-card">
          <span>SUBMISSIONS</span>
          <strong>{submissions.length}</strong>
        </div>
        <div className="admin-stat-card">
          <span>EVALUATED</span>
          <strong>{evaluations.length}</strong>
        </div>
      </div>

      <div className="subtab-bar">
        <button
          className={adminView === "exams" ? "subtab active" : "subtab"}
          onClick={() => setAdminView("exams")}
        >
          Exams &amp; Question Banks ({exams.length})
        </button>
        <button
          className={adminView === "submissions" ? "subtab active" : "subtab"}
          onClick={() => setAdminView("submissions")}
        >
          Submissions &amp; Evaluations ({submissions.length})
        </button>
        <button className="secondary-button" onClick={loadAll} disabled={loading}>
          {loading ? "Syncing..." : "Refresh All"}
        </button>
      </div>

      {adminView === "exams" && (
        <section className="admin-panel">
          <div className="panel-heading">
            <div>
              <span className="eyebrow dark">CRUD OPERATIONS • EXAM SERVICE</span>
              <h2>Examination Catalog</h2>
            </div>
            <button className="primary-button" onClick={openCreateExam}>
              + Create Exam
            </button>
          </div>

          <div className="admin-table">
            <div className="table-header cols-admin-exams">
              <span>Examination</span>
              <span>Category</span>
              <span>Questions</span>
              <span>Duration / Marks</span>
              <span>Status</span>
              <span>Actions</span>
            </div>

            {exams.map((exam) => (
              <div className="table-row cols-admin-exams" key={exam.id}>
                <div>
                  <strong>{exam.title}</strong>
                  <div className="muted-text" style={{ fontSize: 12 }}>
                    ID #{exam.id} • Created by {exam.createdBy || "Admin"}
                  </div>
                </div>
                <span>{exam.category || "-"}</span>
                <span>{exam.questionCount} Qs</span>
                <span>
                  {exam.durationMinutes}m / {exam.totalMarks} pts
                </span>
                <span>
                  <span
                    className={`pill ${
                      exam.status === "PUBLISHED" ? "pill-green" : "pill-amber"
                    }`}
                  >
                    {exam.status}
                  </span>
                </span>
                <div className="action-row">
                  <button
                    className="secondary-button small-btn"
                    onClick={() => openQuestionManager(exam)}
                  >
                    Questions
                  </button>
                  <button
                    className="secondary-button small-btn"
                    onClick={() => openEditExam(exam)}
                  >
                    Edit
                  </button>
                  <button
                    className="secondary-button small-btn"
                    onClick={() => togglePublish(exam)}
                  >
                    {exam.status === "PUBLISHED" ? "Unpublish" : "Publish"}
                  </button>
                  <button
                    className="secondary-button small-btn"
                    onClick={() => openAnalytics(exam)}
                  >
                    Analytics
                  </button>
                  <button
                    className="danger-button small-btn"
                    onClick={() => deleteExam(exam)}
                  >
                    Delete
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>
      )}

      {adminView === "submissions" && (
        <section className="admin-panel">
          <div className="panel-heading">
            <div>
              <span className="eyebrow dark">
                SUBMISSION &amp; EVALUATION SERVICES
              </span>
              <h2>Live Candidate Submissions &amp; Results</h2>
            </div>
          </div>

          {submissions.length === 0 ? (
            <p className="muted-text">
              No student submissions recorded yet. Log in as a student or run an
              exam attempt to see live evaluation results here.
            </p>
          ) : (
            <div className="admin-table">
              <div className="table-header cols-6">
                <span>ID</span>
                <span>Student</span>
                <span>Exam</span>
                <span>Status</span>
                <span>Score</span>
                <span>Duration</span>
              </div>
              {submissions.map((sub) => (
                <div className="table-row cols-6" key={sub.id}>
                  <strong>#{sub.id}</strong>
                  <div>
                    <strong>{sub.studentName || "Student"}</strong>
                    <div className="muted-text" style={{ fontSize: 12 }}>
                      {sub.studentEmail}
                    </div>
                  </div>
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
                    {sub.score != null
                      ? `${sub.score}/${sub.totalMarks} (${sub.percentage}%)`
                      : "-"}
                  </span>
                  <span>
                    {sub.durationSecondsTaken != null
                      ? `${sub.durationSecondsTaken}s`
                      : "In progress"}
                  </span>
                </div>
              ))}
            </div>
          )}
        </section>
      )}

      {/* EXAM CREATE / EDIT MODAL */}
      {examModalOpen && (
        <div className="modal-backdrop">
          <div className="modal-card">
            <div className="modal-header">
              <h2>{editingExamId ? "Edit Examination" : "Create Examination"}</h2>
              <button
                className="close-btn"
                onClick={() => setExamModalOpen(false)}
              >
                ✕
              </button>
            </div>
            <form onSubmit={saveExam} className="modal-form">
              <label>Title</label>
              <input
                required
                value={examForm.title}
                onChange={(e) =>
                  setExamForm({ ...examForm, title: e.target.value })
                }
              />

              <label>Category</label>
              <input
                value={examForm.category}
                onChange={(e) =>
                  setExamForm({ ...examForm, category: e.target.value })
                }
              />

              <label>Description</label>
              <textarea
                rows={3}
                value={examForm.description}
                onChange={(e) =>
                  setExamForm({ ...examForm, description: e.target.value })
                }
              />

              <div className="grid-3">
                <div>
                  <label>Duration (min)</label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={examForm.durationMinutes}
                    onChange={(e) =>
                      setExamForm({
                        ...examForm,
                        durationMinutes: e.target.value,
                      })
                    }
                  />
                </div>
                <div>
                  <label>Total Marks</label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={examForm.totalMarks}
                    onChange={(e) =>
                      setExamForm({ ...examForm, totalMarks: e.target.value })
                    }
                  />
                </div>
                <div>
                  <label>Passing Marks</label>
                  <input
                    type="number"
                    min={1}
                    required
                    value={examForm.passingMarks}
                    onChange={(e) =>
                      setExamForm({ ...examForm, passingMarks: e.target.value })
                    }
                  />
                </div>
              </div>

              <div className="modal-actions">
                <button
                  type="button"
                  className="secondary-button"
                  onClick={() => setExamModalOpen(false)}
                >
                  Cancel
                </button>
                <button type="submit" className="primary-button">
                  {editingExamId ? "Update Exam" : "Create Exam"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* QUESTION BANK CRUD MODAL */}
      {managingExam && (
        <div className="modal-backdrop">
          <div className="modal-card modal-wide">
            <div className="modal-header">
              <div>
                <span className="eyebrow dark">QUESTION BANK CRUD</span>
                <h2>{managingExam.title}</h2>
              </div>
              <button className="close-btn" onClick={() => setManagingExam(null)}>
                ✕
              </button>
            </div>

            <div className="question-manager-grid">
              <form onSubmit={saveQuestion} className="modal-form">
                <h3>{editingQuestionId ? "Edit Question" : "Add New Question"}</h3>
                <label>Question Text</label>
                <textarea
                  rows={2}
                  required
                  value={questionForm.questionText}
                  onChange={(e) =>
                    setQuestionForm({
                      ...questionForm,
                      questionText: e.target.value,
                    })
                  }
                />

                <div className="grid-2">
                  <div>
                    <label>Option A</label>
                    <input
                      required
                      value={questionForm.optionA}
                      onChange={(e) =>
                        setQuestionForm({ ...questionForm, optionA: e.target.value })
                      }
                    />
                  </div>
                  <div>
                    <label>Option B</label>
                    <input
                      required
                      value={questionForm.optionB}
                      onChange={(e) =>
                        setQuestionForm({ ...questionForm, optionB: e.target.value })
                      }
                    />
                  </div>
                  <div>
                    <label>Option C</label>
                    <input
                      required
                      value={questionForm.optionC}
                      onChange={(e) =>
                        setQuestionForm({ ...questionForm, optionC: e.target.value })
                      }
                    />
                  </div>
                  <div>
                    <label>Option D</label>
                    <input
                      required
                      value={questionForm.optionD}
                      onChange={(e) =>
                        setQuestionForm({ ...questionForm, optionD: e.target.value })
                      }
                    />
                  </div>
                </div>

                <div className="grid-2">
                  <div>
                    <label>Correct Option</label>
                    <select
                      value={questionForm.correctOption}
                      onChange={(e) =>
                        setQuestionForm({
                          ...questionForm,
                          correctOption: e.target.value,
                        })
                      }
                    >
                      <option value="A">A</option>
                      <option value="B">B</option>
                      <option value="C">C</option>
                      <option value="D">D</option>
                    </select>
                  </div>
                  <div>
                    <label>Marks</label>
                    <input
                      type="number"
                      min={1}
                      required
                      value={questionForm.marks}
                      onChange={(e) =>
                        setQuestionForm({ ...questionForm, marks: e.target.value })
                      }
                    />
                  </div>
                </div>

                <label>Explanation (shown after evaluation)</label>
                <input
                  value={questionForm.explanation}
                  onChange={(e) =>
                    setQuestionForm({
                      ...questionForm,
                      explanation: e.target.value,
                    })
                  }
                />

                <div className="modal-actions">
                  {editingQuestionId && (
                    <button
                      type="button"
                      className="secondary-button"
                      onClick={() => {
                        setEditingQuestionId(null);
                        setQuestionForm(EMPTY_QUESTION_FORM);
                      }}
                    >
                      Cancel Edit
                    </button>
                  )}
                  <button type="submit" className="primary-button">
                    {editingQuestionId ? "Save Changes" : "+ Add Question"}
                  </button>
                </div>
              </form>

              <div className="question-bank-list">
                <h3>
                  Existing Questions ({managingExam.questions?.length || 0})
                </h3>
                {(managingExam.questions || []).length === 0 ? (
                  <p className="muted-text">No questions added yet.</p>
                ) : (
                  managingExam.questions.map((q, idx) => (
                    <div className="qb-item" key={q.id}>
                      <div className="qb-top">
                        <strong>
                          Q{idx + 1}. {q.questionText}
                        </strong>
                        <span className="pill pill-green">
                          Ans: {q.correctOption} ({q.marks}m)
                        </span>
                      </div>
                      <div className="qb-options">
                        <span>A: {q.optionA}</span>
                        <span>B: {q.optionB}</span>
                        <span>C: {q.optionC}</span>
                        <span>D: {q.optionD}</span>
                      </div>
                      <div className="action-row" style={{ marginTop: 8 }}>
                        <button
                          type="button"
                          className="secondary-button small-btn"
                          onClick={() => startEditQuestion(q)}
                        >
                          Edit
                        </button>
                        <button
                          type="button"
                          className="danger-button small-btn"
                          onClick={() => deleteQuestion(q.id)}
                        >
                          Delete
                        </button>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* EXAM ANALYTICS MODAL */}
      {analytics && (
        <div className="modal-backdrop">
          <div className="modal-card">
            <div className="modal-header">
              <div>
                <span className="eyebrow dark">EVALUATION SERVICE ANALYTICS</span>
                <h2>{analytics.examTitle}</h2>
              </div>
              <button className="close-btn" onClick={() => setAnalytics(null)}>
                ✕
              </button>
            </div>
            <div className="analytics-grid">
              <div className="admin-stat-card">
                <span>SUBMISSIONS</span>
                <strong>{analytics.totalSubmissions}</strong>
              </div>
              <div className="admin-stat-card">
                <span>PASS RATE</span>
                <strong>{analytics.passRatePercentage}%</strong>
              </div>
              <div className="admin-stat-card">
                <span>AVERAGE SCORE</span>
                <strong>{analytics.averageScore}</strong>
              </div>
              <div className="admin-stat-card">
                <span>HIGH / LOW</span>
                <strong>
                  {analytics.highestScore} / {analytics.lowestScore}
                </strong>
              </div>
            </div>
            <div className="modal-actions">
              <button
                className="primary-button"
                onClick={() => setAnalytics(null)}
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </main>
  );
}
