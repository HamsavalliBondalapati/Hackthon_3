import axios from "axios";

const GATEWAY_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

const telemetryListeners = new Set();
const telemetryLog = [];

export function subscribeTelemetry(listener) {
  telemetryListeners.add(listener);
  listener([...telemetryLog]);
  return () => telemetryListeners.delete(listener);
}

export function clearTelemetry() {
  telemetryLog.length = 0;
  telemetryListeners.forEach((fn) => fn([]));
}

function recordTelemetry(entry) {
  telemetryLog.unshift(entry);
  if (telemetryLog.length > 25) telemetryLog.pop();
  telemetryListeners.forEach((fn) => fn([...telemetryLog]));
}

const api = axios.create({
  baseURL: GATEWAY_URL,
  headers: {
    "Content-Type": "application/json",
  },
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  config.metadata = { startTime: performance.now() };
  const token = localStorage.getItem("eduassessToken");
  if (token && !config.skipAuth) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => {
    const duration = Math.round(
      performance.now() - (response.config.metadata?.startTime || performance.now())
    );
    recordTelemetry({
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
      method: (response.config.method || "GET").toUpperCase(),
      url: response.config.url,
      status: response.status,
      durationMs: duration,
      lbTarget: response.headers["x-loadbalancer-target"] || "gateway-local",
      serviceInstance: response.headers["x-service-instance"] || "-",
      gatewayRouted: response.headers["x-gateway-routed"] || "false",
      timestamp: new Date().toLocaleTimeString(),
    });
    return response;
  },
  (error) => {
    const duration = Math.round(
      performance.now() - (error.config?.metadata?.startTime || performance.now())
    );
    const status = error.response?.status || 0;
    recordTelemetry({
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
      method: (error.config?.method || "GET").toUpperCase(),
      url: error.config?.url || "",
      status,
      durationMs: duration,
      lbTarget: error.response?.headers?.["x-loadbalancer-target"] || "-",
      serviceInstance: error.response?.headers?.["x-service-instance"] || "-",
      gatewayRouted: error.response?.headers?.["x-gateway-routed"] || "false",
      timestamp: new Date().toLocaleTimeString(),
      error: error.response?.data?.message || error.message,
    });
    return Promise.reject(error);
  }
);

export function decodeJwtPayload(token) {
  try {
    if (!token) return null;
    const parts = token.split(".");
    if (parts.length !== 3) return null;
    const base64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
    return JSON.parse(atob(base64));
  } catch {
    return null;
  }
}

export const authApi = {
  login: (payload) => api.post("/api/auth/login", payload),
  register: (payload) => api.post("/api/auth/register", payload),
  validate: (token) => api.get(`/api/auth/validate?token=${encodeURIComponent(token)}`),
  me: () => api.get("/api/auth/me"),
};

export const examApi = {
  getPublished: () => api.get("/api/exams/published"),
  getAll: () => api.get("/api/exams"),
  getById: (id) => api.get(`/api/exams/${id}`),
  getPaper: (id) => api.get(`/api/exams/${id}/paper`),
  create: (payload) => api.post("/api/exams", payload),
  update: (id, payload) => api.put(`/api/exams/${id}`, payload),
  publish: (id) => api.put(`/api/exams/${id}/publish`),
  unpublish: (id) => api.put(`/api/exams/${id}/unpublish`),
  remove: (id) => api.delete(`/api/exams/${id}`),
  addQuestion: (examId, payload) => api.post(`/api/exams/${examId}/questions`, payload),
  updateQuestion: (examId, qId, payload) =>
    api.put(`/api/exams/${examId}/questions/${qId}`, payload),
  deleteQuestion: (examId, qId) => api.delete(`/api/exams/${examId}/questions/${qId}`),
  probeInstance: () => api.get("/api/exams/instance"),
};

export const submissionApi = {
  start: (payload) => api.post("/api/submissions/start", payload),
  submit: (payload) => api.post("/api/submissions/submit", payload),
  getById: (id) => api.get(`/api/submissions/${id}`),
  getByStudent: (studentId) => api.get(`/api/submissions/student/${studentId}`),
  getByExam: (examId) => api.get(`/api/submissions/exam/${examId}`),
  getAll: () => api.get("/api/submissions"),
  probeInstance: () => api.get("/api/submissions/instance"),
};

export const evaluationApi = {
  getBySubmission: (submissionId) => api.get(`/api/evaluations/submission/${submissionId}`),
  getByStudent: (studentId) => api.get(`/api/evaluations/student/${studentId}`),
  getAnalytics: (examId) => api.get(`/api/evaluations/exam/${examId}/analytics`),
  getAll: () => api.get("/api/evaluations"),
  probeInstance: () => api.get("/api/evaluations/instance"),
};

export const gatewayApi = {
  discovery: () => api.get("/api/gateway/discovery"),
  rawWithoutToken: (path, method = "get") =>
    axios({
      method,
      url: `${GATEWAY_URL}${path}`,
      timeout: 8000,
    }),
};

export default api;
