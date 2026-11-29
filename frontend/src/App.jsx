import { useState } from "react";
import { examApi, submissionApi } from "./api";
import AdminPortal from "./components/AdminPortal";
import { LoginPage, RegisterPage } from "./components/AuthPages";
import Navbar from "./components/Navbar";
import {
  ExamRunner,
  ResultPage,
  StudentDashboard,
} from "./components/StudentPortal";
import SystemLab from "./components/SystemLab";

function loadSavedSession() {
  try {
    const rawUser = localStorage.getItem("eduassessUser");
    const rawToken = localStorage.getItem("eduassessToken");
    if (rawUser && rawToken) {
      return { user: JSON.parse(rawUser), token: rawToken };
    }
  } catch {
    // ignore corrupted localStorage
  }
  return { user: null, token: null };
}

export default function App() {
  const saved = loadSavedSession();
  const [user, setUser] = useState(saved.user);
  const [token, setToken] = useState(saved.token);
  const [authView, setAuthView] = useState("login"); // "login" | "register"
  const [activeTab, setActiveTab] = useState("home"); // "home" | "system"
  const [activeExamSession, setActiveExamSession] = useState(null); // { paper, submission }
  const [activeResult, setActiveResult] = useState(null); // SubmissionDto

  const handleAuthSuccess = (authResponse) => {
    const loggedUser = {
      userId: authResponse.userId,
      name: authResponse.name,
      email: authResponse.email,
      role: authResponse.role,
    };
    localStorage.setItem("eduassessToken", authResponse.token);
    localStorage.setItem("eduassessUser", JSON.stringify(loggedUser));
    setToken(authResponse.token);
    setUser(loggedUser);
    setActiveTab("home");
    setActiveExamSession(null);
    setActiveResult(null);
  };

  const handleLogout = () => {
    localStorage.removeItem("eduassessToken");
    localStorage.removeItem("eduassessUser");
    setUser(null);
    setToken(null);
    setActiveExamSession(null);
    setActiveResult(null);
    setAuthView("login");
  };

  const handleStartExam = async (exam) => {
    const [paperRes, startRes] = await Promise.all([
      examApi.getPaper(exam.id),
      submissionApi.start({
        examId: exam.id,
        studentId: user.userId,
        studentEmail: user.email,
        studentName: user.name,
      }),
    ]);
    setActiveExamSession({
      paper: paperRes.data,
      submission: startRes.data,
    });
    setActiveResult(null);
  };

  const handleExamSubmitted = (submissionDto) => {
    setActiveExamSession(null);
    setActiveResult(submissionDto);
  };

  if (!user || !token) {
    return authView === "register" ? (
      <RegisterPage
        onAuthSuccess={handleAuthSuccess}
        goLogin={() => setAuthView("login")}
      />
    ) : (
      <LoginPage
        onAuthSuccess={handleAuthSuccess}
        goRegister={() => setAuthView("register")}
      />
    );
  }

  // Dedicated full-screen exam runner when student is actively taking an exam
  if (activeExamSession) {
    return (
      <ExamRunner
        paper={activeExamSession.paper}
        submission={activeExamSession.submission}
        onSubmitted={handleExamSubmitted}
        onCancel={() => setActiveExamSession(null)}
      />
    );
  }

  const isAdmin = user.role?.toUpperCase() === "ADMIN";

  return (
    <div className="app-page">
      <Navbar
        user={user}
        activeTab={activeTab}
        setActiveTab={(tab) => {
          setActiveTab(tab);
          setActiveResult(null);
        }}
        onLogout={handleLogout}
      />

      {activeTab === "system" ? (
        <SystemLab user={user} token={token} />
      ) : activeResult ? (
        <ResultPage
          submission={activeResult}
          goDashboard={() => setActiveResult(null)}
        />
      ) : isAdmin ? (
        <AdminPortal />
      ) : (
        <StudentDashboard
          user={user}
          onStartExam={handleStartExam}
          onViewEvaluation={(sub) => setActiveResult(sub)}
        />
      )}
    </div>
  );
}
