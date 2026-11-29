import { useCallback, useEffect, useState } from "react";
import {
  clearTelemetry,
  decodeJwtPayload,
  examApi,
  gatewayApi,
  subscribeTelemetry,
} from "../api";

export default function SystemLab({ user, token }) {
  const [discovery, setDiscovery] = useState(null);
  const [discoveryError, setDiscoveryError] = useState("");
  const [lbResults, setLbResults] = useState([]);
  const [lbRunning, setLbRunning] = useState(false);
  const [jwtTests, setJwtTests] = useState([]);
  const [jwtRunning, setJwtRunning] = useState(false);
  const [telemetry, setTelemetry] = useState([]);

  const payload = decodeJwtPayload(token);

  useEffect(() => {
    return subscribeTelemetry(setTelemetry);
  }, []);

  const loadDiscovery = useCallback(async () => {
    setDiscoveryError("");
    try {
      const res = await gatewayApi.discovery();
      setDiscovery(res.data);
    } catch (err) {
      setDiscoveryError(
        err.response?.data?.message ||
          "Could not reach API Gateway Discovery endpoint."
      );
    }
  }, []);

  useEffect(() => {
    loadDiscovery();
  }, [loadDiscovery]);

  const runLoadBalancerTest = async () => {
    setLbRunning(true);
    const results = [];
    for (let i = 1; i <= 10; i++) {
      try {
        const res = await examApi.probeInstance();
        results.push({
          seq: i,
          status: res.status,
          instanceId:
            res.data?.instanceId || res.headers["x-service-instance"] || "unknown",
          lbTarget: res.headers["x-loadbalancer-target"] || "unknown",
          port: res.data?.port || "?",
        });
      } catch (err) {
        results.push({
          seq: i,
          status: err.response?.status || 0,
          instanceId: "ERROR",
          lbTarget: err.message,
          port: "-",
        });
      }
    }
    setLbResults(results);
    setLbRunning(false);
  };

  const runJwtSecuritySuite = async () => {
    setJwtRunning(true);
    const checks = [];

    // 1. Protected endpoint WITHOUT token -> expect 401
    try {
      const r = await gatewayApi.rawWithoutToken("/api/exams", "get");
      checks.push({
        name: "Unauthenticated GET /api/exams (No JWT)",
        expected: "401 Unauthorized",
        actual: `${r.status}`,
        passed: false,
      });
    } catch (err) {
      const status = err.response?.status;
      checks.push({
        name: "Unauthenticated GET /api/exams (No JWT)",
        expected: "401 Unauthorized",
        actual: `${status} ${err.response?.data?.message || ""}`,
        passed: status === 401,
      });
    }

    // 2. Authenticated GET /api/exams WITH active JWT -> expect 200
    try {
      const r = await examApi.getAll();
      checks.push({
        name: `Authenticated GET /api/exams (${user.role} JWT)`,
        expected: "200 OK",
        actual: `${r.status} (${r.data?.length ?? 0} exams returned)`,
        passed: r.status === 200,
      });
    } catch (err) {
      checks.push({
        name: `Authenticated GET /api/exams (${user.role} JWT)`,
        expected: "200 OK",
        actual: `${err.response?.status || "ERR"}`,
        passed: false,
      });
    }

    // 3. RBAC check on admin-only internal key endpoint
    try {
      const r = await examApi.probeInstance();
      const internalRes = await fetch(
        "http://localhost:8080/api/exams/1/questions/internal",
        { headers: { Authorization: `Bearer ${token}` } }
      );
      const expectStatus = user.role === "ADMIN" ? 200 : 403;
      checks.push({
        name: `RBAC GET /api/exams/1/questions/internal as ${user.role}`,
        expected:
          user.role === "ADMIN" ? "200 OK (Admin allowed)" : "403 Forbidden (Student blocked)",
        actual: `${internalRes.status} (via ${r.headers["x-loadbalancer-target"] || "gateway"})`,
        passed: internalRes.status === expectStatus,
      });
    } catch (err) {
      checks.push({
        name: "RBAC Internal Key Endpoint Check",
        expected: user.role === "ADMIN" ? "200" : "403",
        actual: err.message,
        passed: false,
      });
    }

    setJwtTests(checks);
    setJwtRunning(false);
  };

  // Tally distribution by instanceId
  const distribution = lbResults.reduce((acc, r) => {
    acc[r.instanceId] = (acc[r.instanceId] || 0) + 1;
    return acc;
  }, {});

  return (
    <main className="dashboard-container">
      <section className="hero-card">
        <div>
          <span className="eyebrow">ARCHITECTURE PRESENTATION &amp; VERIFICATION LAB</span>
          <h1>Microservices, Eureka, JWT &amp; Load Balancing</h1>
          <p>
            Live diagnostics verifying Eureka dynamic service registration, API
            Gateway routing, JWT RBAC security, and Spring Cloud LoadBalancer
            distribution.
          </p>
        </div>
        <div className="hero-stat">
          <strong>{discovery?.totalInstances ?? "-"}</strong>
          <span>Live Instances</span>
        </div>
      </section>

      <div className="lab-grid">
        {/* EUREKA SERVICE REGISTRY */}
        <section className="admin-panel">
          <div className="panel-heading">
            <div>
              <span className="eyebrow dark">NETFLIX EUREKA REGISTRY</span>
              <h2>Registered Microservices</h2>
            </div>
            <button className="secondary-button" onClick={loadDiscovery}>
              Refresh Registry
            </button>
          </div>

          {discoveryError && <div className="alert-error">{discoveryError}</div>}

          {discovery?.services ? (
            <div className="eureka-list">
              {Object.entries(discovery.services).map(([svc, instances]) => (
                <div className="eureka-service-card" key={svc}>
                  <div className="eureka-svc-head">
                    <strong>{svc.toUpperCase()}</strong>
                    <span className="pill pill-green">
                      {instances.length} instance{instances.length !== 1 ? "s" : ""} UP
                    </span>
                  </div>
                  {instances.map((inst) => (
                    <div className="eureka-inst" key={inst.instanceId || inst.uri}>
                      <span>{inst.instanceId || `${inst.host}:${inst.port}`}</span>
                      <code>{inst.uri}</code>
                    </div>
                  ))}
                </div>
              ))}
            </div>
          ) : (
            <p className="muted-text">Querying Eureka via API Gateway...</p>
          )}
        </section>

        {/* LOAD BALANCING VERIFIER */}
        <section className="admin-panel">
          <div className="panel-heading">
            <div>
              <span className="eyebrow dark">SPRING CLOUD LOADBALANCER</span>
              <h2>Round-Robin Load Balancing Test</h2>
            </div>
            <button
              className="primary-button"
              onClick={runLoadBalancerTest}
              disabled={lbRunning}
            >
              {lbRunning ? "Probing..." : "Send 10 LB Requests"}
            </button>
          </div>

          <p className="muted-text" style={{ marginTop: 0 }}>
            Sends 10 requests to <code>GET /api/exams/instance</code> through{" "}
            <code>lb://EXAM-SERVICE</code> on the API Gateway and inspects the
            resolved backend instance port.
          </p>

          {lbResults.length > 0 && (
            <>
              <div className="lb-summary">
                {Object.entries(distribution).map(([inst, count]) => (
                  <div className="lb-chip" key={inst}>
                    <strong>{inst}</strong>
                    <span>{count} / 10 requests</span>
                  </div>
                ))}
              </div>

              <div className="lb-log">
                {lbResults.map((r) => (
                  <div className="lb-row" key={r.seq}>
                    <span>Req #{r.seq}</span>
                    <span className="pill pill-green">{r.status}</span>
                    <code>{r.instanceId}</code>
                    <span className="muted-text">Target: {r.lbTarget}</span>
                  </div>
                ))}
              </div>
            </>
          )}
        </section>
      </div>

      {/* JWT INSPECTOR & SECURITY VERIFIER */}
      <section className="admin-panel">
        <div className="panel-heading">
          <div>
            <span className="eyebrow dark">JWT AUTHENTICATION &amp; RBAC</span>
            <h2>Live Token Claims &amp; Gateway Security Checks</h2>
          </div>
          <button
            className="primary-button"
            onClick={runJwtSecuritySuite}
            disabled={jwtRunning}
          >
            {jwtRunning ? "Testing..." : "Run JWT & RBAC Tests"}
          </button>
        </div>

        <div className="jwt-grid">
          <div className="jwt-box">
            <h3>Decoded JWT Claims</h3>
            <pre className="code-block">
              {JSON.stringify(
                {
                  subject: payload?.sub,
                  userId: payload?.userId,
                  name: payload?.name,
                  role: payload?.role,
                  issuedAt: payload?.iat
                    ? new Date(payload.iat * 1000).toLocaleString()
                    : "-",
                  expiresAt: payload?.exp
                    ? new Date(payload.exp * 1000).toLocaleString()
                    : "-",
                },
                null,
                2
              )}
            </pre>
          </div>

          <div className="jwt-box">
            <h3>Automated Security Assertions</h3>
            {jwtTests.length === 0 ? (
              <p className="muted-text">
                Click &quot;Run JWT &amp; RBAC Tests&quot; to test 401 rejection,
                200 authenticated access, and role-based access control live.
              </p>
            ) : (
              <div className="jwt-checks">
                {jwtTests.map((t, i) => (
                  <div className="jwt-check-row" key={i}>
                    <div>
                      <strong>{t.name}</strong>
                      <div className="muted-text" style={{ fontSize: 12 }}>
                        Expected: {t.expected} • Actual: {t.actual}
                      </div>
                    </div>
                    <span className={`pill ${t.passed ? "pill-green" : "pill-red"}`}>
                      {t.passed ? "PASS" : "FAIL"}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </section>

      {/* LIVE GATEWAY TELEMETRY */}
      <section className="admin-panel">
        <div className="panel-heading">
          <div>
            <span className="eyebrow dark">REAL-TIME HTTP TELEMETRY</span>
            <h2>API Gateway Request Trace ({telemetry.length})</h2>
          </div>
          <button className="secondary-button" onClick={clearTelemetry}>
            Clear Log
          </button>
        </div>

        {telemetry.length === 0 ? (
          <p className="muted-text">
            Interact with the app to see live Gateway-routed requests here.
          </p>
        ) : (
          <div className="admin-table">
            <div className="table-header cols-6">
              <span>Time</span>
              <span>Method &amp; Path</span>
              <span>Status</span>
              <span>Latency</span>
              <span>LB Target</span>
              <span>Instance</span>
            </div>
            {telemetry.map((entry) => (
              <div className="table-row cols-6" key={entry.id}>
                <span>{entry.timestamp}</span>
                <code>
                  {entry.method} {entry.url}
                </code>
                <span>
                  <span
                    className={`pill ${
                      entry.status >= 200 && entry.status < 300
                        ? "pill-green"
                        : "pill-red"
                    }`}
                  >
                    {entry.status || "ERR"}
                  </span>
                </span>
                <span>{entry.durationMs} ms</span>
                <code>{entry.lbTarget}</code>
                <code>{entry.serviceInstance}</code>
              </div>
            ))}
          </div>
        )}
      </section>
    </main>
  );
}
